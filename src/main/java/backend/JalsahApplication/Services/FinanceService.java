package backend.JalsahApplication.Services;



import backend.JalsahApplication.Dto.DailyPoint;
import backend.JalsahApplication.Dto.Request.RefundRequest;
import backend.JalsahApplication.Dto.Response.DoctorFinanceResponse;
import backend.JalsahApplication.Dto.Response.FinanceStatsResponse;
import backend.JalsahApplication.Dto.Response.PaymentResponse;
import backend.JalsahApplication.Entity.DoctorInfo;
import backend.JalsahApplication.Entity.Payment;
import backend.JalsahApplication.Entity.Post;
import backend.JalsahApplication.Mapping.PaymentMapper;
import backend.JalsahApplication.Mapping.PostMapper;
import backend.JalsahApplication.Reposotiry.*;
import backend.JalsahApplication.comon.Enum.PaymentStatus;
import backend.JalsahApplication.comon.Enum.RefundStatus;
import backend.JalsahApplication.comon.Enum.SelectionStatus;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FinanceService {

    private record Totals(BigDecimal sum, long count) {
    }

    private final PaymentRepository paymentRepository;
    private final RefundRequestRepository refundRepository;
    private final DoctorCaseSelectionRepository selectionRepository;
    private final PostRepository postRepository;
    private final DoctorInfoRepository doctorInfoRepository;
    private final PaymentMapper paymentMapper;
    private final PostMapper postMapper;
    private final RefundService refundService;
    private final AccountGuard guard;

    @Value("${app.timezone:Africa/Cairo}")
    private String timezone;

    @Value("${app.booking.max-attempts:2}")
    private int maxAttempts;

    @Transactional(readOnly = true)
    public FinanceStatsResponse overall(String adminId, int days) {
        Instant from = Instant.now().minus(Duration.ofDays(Math.min(Math.max(days, 1), 365)));

        Map<Object, Totals> pay = totals(paymentRepository.totalsByStatus());
        Map<Object, Totals> ref = totals(refundRepository.totalsByStatus());
        BigDecimal revenue = sum(pay, PaymentStatus.APPROVED);
        BigDecimal refunds = sum(ref, RefundStatus.APPROVED);

        List<DailyPoint> daily = daily(
                paymentRepository.findAllByStatusAndCreatedAtAfter(PaymentStatus.APPROVED, from),
                refundRepository.findAllByStatusAndCreatedAtAfter(RefundStatus.APPROVED, from));

        return new FinanceStatsResponse(revenue, refunds, revenue.subtract(refunds), daily,
                paymentResponses(adminId, true,
                        paymentRepository.findTop20ByStatusOrderByCreatedAtDesc(PaymentStatus.APPROVED)),
                refundService.toResponses(adminId, true,
                        refundRepository.findTop20ByStatusOrderByCreatedAtDesc(RefundStatus.APPROVED)));
    }


    @Transactional(readOnly = true)
    public DoctorFinanceResponse forDoctorAsAdmin(String adminId, String doctorUserId) {
        doctorInfoRepository.findByUserId(doctorUserId).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        return forDoctor(adminId, true, doctorUserId);
    }

    @Transactional(readOnly = true)
    public DoctorFinanceResponse forMe(String doctorUserId) {
        guard.activeDoctor(doctorUserId);
        return forDoctor(doctorUserId, false, doctorUserId);
    }

    private DoctorFinanceResponse forDoctor(String viewerId, boolean admin, String doctorId) {
        Map<Object, Totals> pay = totals(paymentRepository.totalsByStatusForDoctor(doctorId));
        Map<Object, Totals> ref = totals(refundRepository.totalsByStatusForDoctor(doctorId));
        Map<Object, Totals> sel = totals2(selectionRepository.countByStatusForDoctor(doctorId));

        BigDecimal spent = sum(pay, PaymentStatus.APPROVED);
        BigDecimal pendingAmount = sum(pay, PaymentStatus.PENDING);
        BigDecimal refunded = sum(ref, RefundStatus.APPROVED);
        BigDecimal pendingRefund = sum(ref, RefundStatus.PENDING);
        BigDecimal requested = pendingRefund.add(refunded).add(sum(ref, RefundStatus.REJECTED));

        long totalBookings = sel.values().stream().mapToLong(Totals::count).sum();

        Instant yearAgo = Instant.now().minus(Duration.ofDays(365));
        List<DailyPoint> spending = daily(
                paymentRepository.findAllByDoctorIdAndStatusAndCreatedAtAfter(doctorId, PaymentStatus.APPROVED, yearAgo),
                List.of(), false);

        return new DoctorFinanceResponse(
                spent, refunded, pendingAmount, pendingRefund, requested,
                spent.add(pendingAmount),
                totalBookings,
                count(sel, SelectionStatus.APPROVED),
                count(sel, SelectionStatus.CANCELLED),
                count(ref, RefundStatus.PENDING),
                count(ref, RefundStatus.APPROVED),
                count(ref, RefundStatus.REJECTED),
                postRepository.countRejectionsByDoctor(doctorId),
                postRepository.countRestrictedPostsByDoctor(doctorId, maxAttempts),
                paymentResponses(viewerId, admin, paymentRepository.findTop50ByDoctorIdOrderByCreatedAtDesc(doctorId)),
                refundService.toResponses(viewerId, admin, refundRepository.findTop50ByDoctorIdOrderByCreatedAtDesc(doctorId)),
                spending);
    }


    private List<PaymentResponse> paymentResponses(String viewerId, boolean admin, List<Payment> payments) {
        if (payments.isEmpty()) {
            return List.of();
        }
        List<String> postIds = payments.stream().map(Payment::getPostId).distinct().toList();
        List<String> doctorIds = payments.stream().map(Payment::getDoctorId).distinct().toList();
        Map<String, Post> posts = postRepository.findAllById(postIds).stream()
                .collect(Collectors.toMap(Post::getId, Function.identity()));
        Map<String, DoctorInfo> doctors = doctorInfoRepository.findAllByUserIdIn(doctorIds).stream()
                .collect(Collectors.toMap(d -> d.getUser().getId(), Function.identity()));

        return payments.stream().map(p -> {
            Post post = posts.get(p.getPostId());
            DoctorInfo doctor = doctors.get(p.getDoctorId());
            return paymentMapper.toResponse(p,
                    post == null ? null : postMapper.toResponse(post, viewerId, admin),
                    doctor == null ? null : paymentMapper.toDoctorSummary(doctor));
        }).toList();
    }

    private List<DailyPoint> daily(List<Payment> payments, List<RefundRequest> refunds) {
        return daily(payments, refunds, true);
    }

    private List<DailyPoint> daily(List<Payment> payments, List<RefundRequest> refunds, boolean subtractRefunds) {
        ZoneId zone = ZoneId.of(timezone);
        TreeMap<LocalDate, BigDecimal> byDay = new TreeMap<>();
        for (Payment p : payments) {
            byDay.merge(p.getCreatedAt().atZone(zone).toLocalDate(), p.getAmount(), BigDecimal::add);
        }
        if (subtractRefunds) {
            for (RefundRequest r : refunds) {
                if (r.getRefundAmount() != null) {
                    byDay.merge(r.getCreatedAt().atZone(zone).toLocalDate(), r.getRefundAmount().negate(), BigDecimal::add);
                }
            }
        }
        return byDay.entrySet().stream().map(e -> new DailyPoint(e.getKey().toString(), e.getValue())).toList();
    }

    private Map<Object, Totals> totals(List<Object[]> rows) {
        Map<Object, Totals> map = new HashMap<>();
        for (Object[] r : rows) {
            map.put(r[0], new Totals(toBig(r[1]), ((Number) r[2]).longValue()));
        }
        return map;
    }

    private Map<Object, Totals> totals2(List<Object[]> rows) {
        Map<Object, Totals> map = new HashMap<>();
        for (Object[] r : rows) {
            map.put(r[0], new Totals(BigDecimal.ZERO, ((Number) r[1]).longValue()));
        }
        return map;
    }

    private BigDecimal sum(Map<Object, Totals> map, Object status) {
        Totals t = map.get(status);
        return t == null ? BigDecimal.ZERO : t.sum();
    }

    private long count(Map<Object, Totals> map, Object status) {
        Totals t = map.get(status);
        return t == null ? 0 : t.count();
    }

    private BigDecimal toBig(Object o) {
        return o instanceof BigDecimal b ? b : new BigDecimal(o.toString());
    }
}
