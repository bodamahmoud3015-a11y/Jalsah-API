package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Request.CreateRefundRequest;
import backend.JalsahApplication.Dto.Request.RefundRequest;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Dto.Response.PostResponse;
import backend.JalsahApplication.Dto.Response.RefundResponse;
import backend.JalsahApplication.Dto.Response.RefundStatusResponse;
import backend.JalsahApplication.Entity.DoctorInfo;
import backend.JalsahApplication.Entity.Payment;
import backend.JalsahApplication.Entity.Post;
import backend.JalsahApplication.Mapping.PostMapper;
import backend.JalsahApplication.Reposotiry.DoctorInfoRepository;
import backend.JalsahApplication.Reposotiry.PaymentRepository;
import backend.JalsahApplication.Reposotiry.PostRepository;
import backend.JalsahApplication.Reposotiry.RefundRequestRepository;
import backend.JalsahApplication.comon.Enum.FileKind;
import backend.JalsahApplication.comon.Enum.PaymentStatus;
import backend.JalsahApplication.comon.Enum.RefundStatus;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RefundService {

    private static final Set<String> METHODS = Set.of("vodafone_cash", "instapay");
    private static final int MAX_REQUESTS_PER_CASE = 3;

    private final RefundRequestRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final PostRepository postRepository;
    private final DoctorInfoRepository doctorInfoRepository;
    private final AccountGuard guard;
    private final FileStorageService storage;
    private final NotificationService notificationService;
    private final PostMapper postMapper;


    @Transactional
    public RefundStatusResponse request(String userId, CreateRefundRequest req) {
        guard.activeDoctor(userId);

        Post post = postRepository.findByIdForUpdate(req.postId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));

        if (!post.isBooked() || !userId.equals(post.getBookedBy())) {
            throw new ApiException(ErrorCode.REFUND_NOT_ALLOWED);
        }
        Payment payment = paymentRepository
                .findFirstByDoctorIdAndPostIdAndStatusOrderByCreatedAtDesc(userId, post.getId(), PaymentStatus.APPROVED)
                .orElseThrow(() -> new ApiException(ErrorCode.REFUND_NOT_ALLOWED));

        if (refundRepository.existsByPostIdAndDoctorIdAndStatusIn(post.getId(), userId,
                List.of(RefundStatus.PENDING, RefundStatus.APPROVED))) {
            throw new ApiException(ErrorCode.REFUND_ALREADY_EXISTS);
        }
        if (refundRepository.countByPostIdAndDoctorId(post.getId(), userId) >= MAX_REQUESTS_PER_CASE) {
            throw new ApiException(ErrorCode.REFUND_NOT_ALLOWED, "تم استنفاد عدد طلبات الاسترداد لهذه الحالة");
        }

        String method = normalizeMethod(req.refundMethod());
        String target = validateAccount(method, req.refundTarget());

        refundRepository.save(RefundRequest.builder()
                .postId(post.getId())
                .doctorId(userId)
                .refundMethod(method)
                .refundTarget(target)
                .reason(req.reason().trim())
                .refundAmount(payment.getAmount())
                .build());

        notificationService.notifyAdmins("طلب استرداد جديد", "يوجد طلب استرداد مالي جديد في انتظار المراجعة",
                "refund_request", Map.of("post_id", post.getId(), "doctor_id", userId));
        return new RefundStatusResponse("pending", null, null);
    }

    @Transactional
    public void cancelPending(String userId, String postId) {
        guard.activeDoctor(userId);
        refundRepository.deletePending(postId, userId, RefundStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public RefundStatusResponse status(String userId, String postId) {
        guard.activeDoctor(userId);
        return refundRepository.findFirstByPostIdAndDoctorIdOrderByCreatedAtDesc(postId, userId)
                .map(r -> new RefundStatusResponse(
                        r.getStatus().json(),
                        r.getStatus() == RefundStatus.APPROVED ? storage.url(FileKind.REFUND, r.getRefundScreenshotFile()) : null,
                        r.getAdminNotes()))
                .orElse(new RefundStatusResponse("none", null, null));
    }


    @Transactional(readOnly = true)
    public PageResponse<RefundResponse> adminList(String adminId, int page, int size, String status, String query) {
        RefundStatus filter = RefundStatus.fromJson(status);
        Collection<RefundStatus> statuses = (filter == null) ? EnumSet.allOf(RefundStatus.class) : EnumSet.of(filter);

        Page<RefundRequest> result = refundRepository.search(statuses, likePattern(query),
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                        Sort.by(Sort.Order.desc("createdAt"))));

        List<RefundResponse> content = toResponses(adminId, true, result.getContent());
        return PageResponse.from(new PageImpl<>(content, result.getPageable(), result.getTotalElements()));
    }

    @Transactional
    public RefundResponse approve(String adminId, String refundId, String notes, MultipartFile screenshot) {
        RefundRequest refund = refundRepository.findByIdForUpdate(refundId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        if (refund.getStatus() != RefundStatus.PENDING) {
            throw new ApiException(ErrorCode.REFUND_ALREADY_REVIEWED);
        }

        String file = storage.save(FileKind.REFUND, screenshot);
        try {
            refund.setStatus(RefundStatus.APPROVED);
            refund.setRefundScreenshotFile(file);
            refund.setAdminNotes(cleanNotes(notes));
            refund.setReviewedBy(adminId);
            refund.setReviewedAt(Instant.now());

            notificationService.notifyUser(refund.getDoctorId(), "تم تأكيد استرداد أموالك",
                    "تم تأكيد طلب استرداد العمولة وتحويل المبلغ إليك. اضغط لمشاهدة إثبات التحويل.",
                    "refund_approved", Map.of("post_id", refund.getPostId()));

            return toResponses(adminId, true, List.of(refund)).get(0);
        } catch (RuntimeException e) {
            storage.deleteQuietly(FileKind.REFUND, file);
            throw e;
        }
    }

    @Transactional
    public RefundResponse reject(String adminId, String refundId, String notes) {
        RefundRequest refund = refundRepository.findByIdForUpdate(refundId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        if (refund.getStatus() != RefundStatus.PENDING) {
            throw new ApiException(ErrorCode.REFUND_ALREADY_REVIEWED);
        }
        refund.setStatus(RefundStatus.REJECTED);
        refund.setAdminNotes(cleanNotes(notes));
        refund.setReviewedBy(adminId);
        refund.setReviewedAt(Instant.now());

        String note = refund.getAdminNotes();
        notificationService.notifyUser(refund.getDoctorId(), "تم رفض طلب الاسترداد",
                note != null ? "سبب الرفض: " + note : "تم رفض طلب استرداد العمولة.",
                "refund_rejected", Map.of("post_id", refund.getPostId()));

        return toResponses(adminId, true, List.of(refund)).get(0);
    }


    @Transactional(readOnly = true)
    public List<RefundResponse> toResponses(String viewerId, boolean viewerIsAdmin, List<RefundRequest> refunds) {
        if (refunds.isEmpty()) {
            return List.of();
        }
        List<String> postIds = refunds.stream().map(RefundRequest::getPostId).distinct().toList();
        List<String> doctorIds = refunds.stream().map(RefundRequest::getDoctorId).distinct().toList();

        Map<String, Post> posts = postRepository.findAllById(postIds).stream()
                .collect(Collectors.toMap(Post::getId, Function.identity()));
        Map<String, DoctorInfo> doctors = doctorInfoRepository.findAllByUserIdIn(doctorIds).stream()
                .collect(Collectors.toMap(d -> d.getUser().getId(), Function.identity()));
        Map<String, Payment> payments = new HashMap<>();
        paymentRepository.findAllByPostIdInAndStatus(postIds, PaymentStatus.APPROVED)
                .forEach(p -> payments.put(p.getPostId() + "|" + p.getDoctorId(), p));

        return refunds.stream().map(r -> {
            Post post = posts.get(r.getPostId());
            DoctorInfo doctor = doctors.get(r.getDoctorId());
            Payment payment = payments.get(r.getPostId() + "|" + r.getDoctorId());
            PostResponse postResponse = post == null ? null : postMapper.toResponse(post, viewerId, viewerIsAdmin);

            return new RefundResponse(
                    r.getId(), r.getCreatedAt(), r.getPostId(), r.getDoctorId(),
                    r.getRefundMethod(), r.getRefundTarget(), r.getReason(),
                    r.getStatus().json(), r.getAdminNotes(),
                    r.getStatus() == RefundStatus.APPROVED ? storage.url(FileKind.REFUND, r.getRefundScreenshotFile()) : null,
                    r.getRefundAmount(),
                    doctor == null ? null : doctor.getFullName(),
                    doctor == null ? null : doctor.getPhone(),
                    postResponse == null ? null : postResponse.name(),
                    postResponse,
                    payment == null ? null : new RefundResponse.PaymentInfo(
                            payment.getMethod(), payment.getAmount(), payment.getSenderInfo(), payment.getTransferDatetime())
            );
        }).toList();
    }


    private String normalizeMethod(String method) {
        String m = method == null ? "" : method.trim().toLowerCase();
        if (!METHODS.contains(m)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "طريقة الاسترداد غير صحيحة");
        }
        return m;
    }

    private String validateAccount(String method, String value) {
        String s = value == null ? "" : value.trim();
        boolean ok = "vodafone_cash".equals(method)
                ? s.matches("^\\+?[0-9]{8,15}$")
                : s.matches("^[A-Za-z0-9._@-]{3,100}$");
        if (!ok) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR,
                    "vodafone_cash".equals(method) ? "رقم المحفظة غير صحيح" : "اسم مستخدم إنستاباي غير صحيح");
        }
        return s;
    }

    private String cleanNotes(String notes) {
        if (notes == null || notes.isBlank()) {
            return null;
        }
        String n = notes.trim();
        if (n.length() > 500) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "الملاحظات طويلة جداً");
        }
        return n;
    }

    private String likePattern(String query) {
        if (query == null) return "%";
        String q = query.trim().toLowerCase().replace("%", "").replace("_", "").replace("\\", "");
        return q.isEmpty() ? "%" : "%" + q + "%";
    }
}
