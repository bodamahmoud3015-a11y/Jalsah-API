package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Request.RefundRequest;
import backend.JalsahApplication.Dto.Response.MyBookingResponse;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Entity.DoctorCaseSelection;
import backend.JalsahApplication.Entity.Payment;
import backend.JalsahApplication.Entity.Post;
import backend.JalsahApplication.Mapping.PaymentMapper;
import backend.JalsahApplication.Mapping.PostMapper;
import backend.JalsahApplication.Reposotiry.DoctorCaseSelectionRepository;
import backend.JalsahApplication.Reposotiry.PaymentRepository;
import backend.JalsahApplication.Reposotiry.PostRepository;
import backend.JalsahApplication.Reposotiry.RefundRequestRepository;
import backend.JalsahApplication.comon.Enum.FileKind;
import backend.JalsahApplication.comon.Enum.RefundStatus;
import backend.JalsahApplication.comon.Enum.SelectionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingQueryService {

    private final DoctorCaseSelectionRepository selectionRepository;
    private final PostRepository postRepository;
    private final PaymentRepository paymentRepository;
    private final RefundRequestRepository refundRepository;
    private final AccountGuard guard;
    private final FileStorageService storage;
    private final PostMapper postMapper;
    private final PaymentMapper paymentMapper;

    @Value("${app.booking.lock-minutes:5}")
    private long lockMinutes;

    @Transactional(readOnly = true)
    public PageResponse<MyBookingResponse> list(String userId, int page, int size) {
        guard.activeDoctor(userId);
        Page<DoctorCaseSelection> result = selectionRepository.findAllByDoctorId(userId,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                        Sort.by(Sort.Order.desc("lockedAt"))));

        List<String> postIds = result.getContent().stream().map(DoctorCaseSelection::getPostId).toList();
        Map<String, Post> posts = postRepository.findAllById(postIds).stream()
                .collect(Collectors.toMap(Post::getId, Function.identity()));
        Map<String, Payment> payments = latestPayments(userId, postIds);
        Map<String, RefundRequest> refunds = latestRefunds(userId, postIds);

        return PageResponse.from(result.map(s -> toResponse(userId, s, posts.get(s.getPostId()),
                payments.get(s.getPostId()), refunds.get(s.getPostId()))));
    }

    @Transactional(readOnly = true)
    public Optional<MyBookingResponse> byPost(String userId, String postId) {
        guard.activeDoctor(userId);
        return selectionRepository.findByPostIdAndDoctorId(postId, userId).map(s -> {
            Post post = postRepository.findById(postId).orElse(null);
            Payment payment = latestPayments(userId, List.of(postId)).get(postId);
            RefundRequest refund = latestRefunds(userId, List.of(postId)).get(postId);
            return toResponse(userId, s, post, payment, refund);
        });
    }

    private Map<String, Payment> latestPayments(String userId, List<String> postIds) {
        Map<String, Payment> map = new HashMap<>();
        if (postIds.isEmpty()) return map;
        paymentRepository.findAllByDoctorIdAndPostIdIn(userId, postIds).stream()
                .sorted(Comparator.comparing(Payment::getCreatedAt))
                .forEach(p -> map.put(p.getPostId(), p));
        return map;
    }

    private Map<String, RefundRequest> latestRefunds(String userId, List<String> postIds) {
        Map<String, RefundRequest> map = new HashMap<>();
        if (postIds.isEmpty()) return map;
        refundRepository.findAllByDoctorIdAndPostIdIn(userId, postIds).stream()
                .sorted(Comparator.comparing(RefundRequest::getCreatedAt))
                .forEach(r -> map.put(r.getPostId(), r));
        return map;
    }

    private MyBookingResponse toResponse(String userId, DoctorCaseSelection s, Post post,
                                         Payment payment, RefundRequest refund) {
        boolean refunded = refund != null && refund.getStatus() == RefundStatus.APPROVED;
        Instant startedAt = s.getLockedAt() != null ? s.getLockedAt() : s.getCreatedAt();
        Instant expiresAt = (s.getStatus() == SelectionStatus.PENDING_PAYMENT && s.getLockedAt() != null)
                ? s.getLockedAt().plus(Duration.ofMinutes(lockMinutes)) : null;

        return new MyBookingResponse(
                s.getId(), s.getPostId(), s.getDoctorId(), s.isBooked(),
                plain(s.getPrice()),
                refunded ? "refunded" : s.getStatus().json(),
                startedAt, expiresAt,
                post == null ? null : postMapper.toResponse(post, userId, false),
                payment == null ? null : payment.getStatus().json(),
                payment == null ? null : payment.getRejectionReason(),
                payment == null ? null : paymentMapper.toResponse(payment, null, null),
                refund == null ? null : refund.getStatus().json(),
                refunded ? storage.url(FileKind.REFUND, refund.getRefundScreenshotFile()) : null,
                refund == null ? null : refund.getCreatedAt(),
                refund == null ? null : refund.getAdminNotes()
        );
    }

    private static String plain(BigDecimal v) {
        return v == null ? null : v.stripTrailingZeros().toPlainString();
    }
}
