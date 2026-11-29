package backend.JalsahApplication.Dto.Request;


import backend.JalsahApplication.comon.BaseEntity;
import backend.JalsahApplication.comon.Enum.RefundStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "refund_requests", indexes = {
        @Index(name = "idx_refund_post_doctor", columnList = "post_id, doctor_id"),
        @Index(name = "idx_refund_status_created", columnList = "status, created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RefundRequest extends BaseEntity {

    @Column(name = "post_id", nullable = false, length = 36)
    private String postId;

    @Column(name = "doctor_id", nullable = false, length = 36)
    private String doctorId;

    @Column(name = "refund_method", nullable = false, length = 20)
    private String refundMethod;

    @Column(name = "refund_target", nullable = false, length = 100)
    private String refundTarget;

    @Column(nullable = false, length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private RefundStatus status = RefundStatus.PENDING;

    @Column(name = "admin_notes", length = 500)
    private String adminNotes;

    @Column(name = "refund_screenshot_file", length = 100)
    private String refundScreenshotFile;

    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "reviewed_by", length = 36)
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;
}
