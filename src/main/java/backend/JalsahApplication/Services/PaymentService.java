package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Dto.Response.PaymentInfoResponse;
import backend.JalsahApplication.Dto.Response.PaymentResponse;
import backend.JalsahApplication.Entity.*;
import backend.JalsahApplication.Mapping.PaymentMapper;
import backend.JalsahApplication.Mapping.PostMapper;
import backend.JalsahApplication.Reposotiry.*;
import backend.JalsahApplication.comon.Enum.*;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Set<String> METHODS = Set.of("vodafone_cash", "instapay");
    private static final int MAX_PAGE_SIZE = 50;

    private final PaymentRepository paymentRepository;
    private final DoctorPaymentInfoRepository infoRepository;
    private final DoctorCaseSelectionRepository selectionRepository;
    private final PostRepository postRepository;
    private final DoctorInfoRepository doctorInfoRepository;
    private final UserRepository userRepository;
    private final FileStorageService storage;
    private final PaymentMapper mapper;
    private final PostMapper postMapper;
    private final NotificationService notificationService;

    @Value("${app.booking.lock-minutes:5}")
    private long lockMinutes;

    @Value("${app.payment.commission-multiplier:1}")
    private BigDecimal multiplier;

    @Value("${app.timezone:Africa/Cairo}")
    private String timezone;


    @Transactional
    public PaymentResponse submit(String userId, String postId, String method, String senderInfo,
                                  BigDecimal amount, String transferDatetime, MultipartFile screenshot) {
        activeDoctor(userId);

        if (postId == null || postId.isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "رقم الحالة مطلوب");
        }
        String normalizedMethod = normalizeMethod(method);
        String sender = validateSender(normalizedMethod, senderInfo);
        Instant transferAt = parseTransferTime(transferDatetime);

        Post post = postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        if (post.isBooked()) {
            throw new ApiException(ErrorCode.POST_UNAVAILABLE);
        }

        // The doctor must hold an ACTIVE lock on this exact case
        DoctorCaseSelection selection = selectionRepository.findByPostIdAndDoctorId(postId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.BOOKING_EXPIRED));
        if (selection.getStatus() == SelectionStatus.PENDING_REVIEW) {
            throw new ApiException(ErrorCode.BOOKING_UNDER_REVIEW, "تم إرسال إيصال الدفع بالفعل وهو قيد المراجعة");
        }
        boolean lockValid = selection.getStatus() == SelectionStatus.PENDING_PAYMENT
                && userId.equals(post.getLockedBy())
                && selection.getLockedAt() != null
                && selection.getLockedAt().plus(Duration.ofMinutes(lockMinutes)).isAfter(Instant.now());
        if (!lockValid) {
            throw new ApiException(ErrorCode.BOOKING_EXPIRED);
        }

        if (amount == null || amount.compareTo(expectedAmount(post.getPrice())) != 0) {
            throw new ApiException(ErrorCode.AMOUNT_MISMATCH);
        }

        String storedFile = storage.save(FileKind.PAYMENT, screenshot);
        try {
            Payment payment = paymentRepository.save(Payment.builder()
                    .doctorId(userId)
                    .postId(postId)
                    .method(normalizedMethod)
                    .senderInfo(sender)
                    .amount(expectedAmount(post.getPrice()))
                    .screenshotFile(storedFile)
                    .transferDatetime(transferAt)
                    .build());

            selection.setStatus(SelectionStatus.PENDING_REVIEW);
            saveDoctorPaymentInfo(userId, normalizedMethod, sender);

            notificationService.notifyAdmins("طلب دفع جديد", "يوجد إيصال دفع جديد في انتظار المراجعة",
                    "payment_request", Map.of("post_id", postId, "doctor_id", userId));

            return mapper.toResponse(payment, null, null);
        } catch (RuntimeException e) {
            storage.deleteQuietly(FileKind.PAYMENT, storedFile);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public Optional<PaymentResponse> latest(String userId, String postId) {
        activeDoctor(userId);
        return paymentRepository.findFirstByDoctorIdAndPostIdOrderByCreatedAtDesc(userId, postId)
                .map(p -> mapper.toResponse(p, null, null));
    }

    @Transactional(readOnly = true)
    public PaymentInfoResponse myInfo(String userId) {
        activeDoctor(userId);
        return infoRepository.findByDoctorId(userId)
                .map(i -> new PaymentInfoResponse(userId, i.getVodafoneNumber(), i.getInstapayUsername()))
                .orElse(new PaymentInfoResponse(userId, null, null));
    }


    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> adminList(String adminId, int page, int size, String status, String query) {
        PaymentStatus filter = PaymentStatus.fromJson(status);
        var statuses = (filter == null) ? EnumSet.allOf(PaymentStatus.class) : EnumSet.of(filter);

        Page<Payment> result = paymentRepository.search(statuses, likePattern(query),
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                        Sort.by(Sort.Order.desc("createdAt"))));

        // load posts and doctors in two queries (not one per row)
        List<String> postIds = result.getContent().stream().map(Payment::getPostId).distinct().toList();
        List<String> doctorIds = result.getContent().stream().map(Payment::getDoctorId).distinct().toList();
        Map<String, Post> posts = postRepository.findAllById(postIds).stream()
                .collect(Collectors.toMap(Post::getId, Function.identity()));
        Map<String, DoctorInfo> doctors = doctorInfoRepository.findAllByUserIdIn(doctorIds).stream()
                .collect(Collectors.toMap(d -> d.getUser().getId(), Function.identity()));

        return PageResponse.from(result.map(p -> {
            Post post = posts.get(p.getPostId());
            DoctorInfo doctor = doctors.get(p.getDoctorId());
            return mapper.toResponse(p,
                    post == null ? null : postMapper.toResponse(post, adminId, true),
                    doctor == null ? null : mapper.toDoctorSummary(doctor));
        }));
    }

    @Transactional
    public PaymentResponse approve(String adminId, String paymentId) {
        Payment payment = lockPayment(paymentId);
        Post post = postRepository.findByIdForUpdate(payment.getPostId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        DoctorCaseSelection selection = requireReviewable(payment);

        if (post.isBooked()) {
            throw new ApiException(ErrorCode.POST_UNAVAILABLE);
        }

        Instant now = Instant.now();
        payment.setStatus(PaymentStatus.APPROVED);
        payment.setPaymentVerified(true);
        payment.setRejectionReason(null);
        payment.setReviewedBy(adminId);
        payment.setReviewedAt(now);

        selection.setStatus(SelectionStatus.APPROVED);
        selection.setBooked(true);

        post.setBooked(true);
        post.setBookedBy(payment.getDoctorId());
        post.setBookDate(now);

        notificationService.notifyUser(payment.getDoctorId(), "تم تأكيد حجز الحالة",
                "لقد تم تأكيد إيصال الدفع بنجاح. يمكنك الآن الدخول للحالة.",
                "payment_status", Map.of("post_id", payment.getPostId(), "status", "approved"));

        return mapper.toResponse(payment, null, null);
    }

    @Transactional
    public PaymentResponse reject(String adminId, String paymentId, String reason) {
        Payment payment = lockPayment(paymentId);
        Post post = postRepository.findByIdForUpdate(payment.getPostId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        DoctorCaseSelection selection = requireReviewable(payment);

        payment.setStatus(PaymentStatus.REJECTED);
        payment.setPaymentVerified(false);
        payment.setRejectionReason(reason == null || reason.isBlank() ? null : reason.trim());
        payment.setReviewedBy(adminId);
        payment.setReviewedAt(Instant.now());

        selection.setStatus(SelectionStatus.REJECTED);
        selection.setBooked(false);

        if (payment.getDoctorId().equals(post.getLockedBy())) {
            post.setLockedBy(null);
            post.setLockedAt(null);
        }

        notificationService.notifyUser(payment.getDoctorId(), "تم رفض إيصال الدفع",
                payment.getRejectionReason() != null
                        ? "تم رفض إيصال الدفع: " + payment.getRejectionReason()
                        : "عذراً، لقد تم رفض إيصال الدفع. برجاء مراجعة الإدارة.",
                "payment_status", Map.of("post_id", payment.getPostId(), "status", "rejected"));

        return mapper.toResponse(payment, null, null);
    }


    private Payment lockPayment(String paymentId) {
        return paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
    }

    private DoctorCaseSelection requireReviewable(Payment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ApiException(ErrorCode.PAYMENT_ALREADY_REVIEWED);
        }
        DoctorCaseSelection selection = selectionRepository
                .findByPostIdAndDoctorId(payment.getPostId(), payment.getDoctorId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        if (selection.getStatus() != SelectionStatus.PENDING_REVIEW) {
            throw new ApiException(ErrorCode.PAYMENT_ALREADY_REVIEWED);
        }
        return selection;
    }

    private void saveDoctorPaymentInfo(String userId, String method, String sender) {
        DoctorPaymentInfo info = infoRepository.findByDoctorId(userId)
                .orElseGet(() -> DoctorPaymentInfo.builder().doctorId(userId).build());
        if ("vodafone_cash".equals(method)) {
            info.setVodafoneNumber(sender);
        } else {
            info.setInstapayUsername(sender);
        }
        infoRepository.save(info);
    }

    private BigDecimal expectedAmount(BigDecimal price) {
        return price.multiply(multiplier).setScale(0, RoundingMode.HALF_UP);
    }

    private String normalizeMethod(String method) {
        String m = method == null ? "" : method.trim().toLowerCase();
        if (!METHODS.contains(m)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "طريقة الدفع غير صحيحة");
        }
        return m;
    }

    private String validateSender(String method, String senderInfo) {
        String s = senderInfo == null ? "" : senderInfo.trim();
        boolean ok = "vodafone_cash".equals(method)
                ? s.matches("^\\+?[0-9]{8,15}$")
                : s.matches("^[A-Za-z0-9._@-]{3,100}$");
        if (!ok) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR,
                    "vodafone_cash".equals(method) ? "رقم المحفظة غير صحيح" : "اسم مستخدم إنستاباي غير صحيح");
        }
        return s;
    }

    private Instant parseTransferTime(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "تاريخ ووقت التحويل مطلوب");
        }
        Instant t;
        try {
            t = OffsetDateTime.parse(raw.trim()).toInstant();
        } catch (DateTimeParseException e) {
            try {
                t = LocalDateTime.parse(raw.trim()).atZone(ZoneId.of(timezone)).toInstant();
            } catch (DateTimeParseException e2) {
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "تاريخ التحويل غير صحيح");
            }
        }
        Instant now = Instant.now();
        if (t.isAfter(now.plus(Duration.ofMinutes(5))) || t.isBefore(now.minus(Duration.ofHours(24)))) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "تاريخ التحويل غير منطقي");
        }
        return t;
    }

    private String likePattern(String query) {
        if (query == null) {
            return "%";
        }
        String q = query.trim().toLowerCase().replace("%", "").replace("_", "").replace("\\", "");
        return q.isEmpty() ? "%" : "%" + q + "%";
    }

    private User activeDoctor(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
        if (user.getRole() != Role.DOCTOR) {
            throw new ApiException(ErrorCode.FORBIDDEN);
        }
        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new ApiException(ErrorCode.ACCOUNT_BLOCKED);
        }
        if (user.getStatus() == UserStatus.PENDING) {
            throw new ApiException(ErrorCode.ACCOUNT_PENDING);
        }
        return user;
    }
}