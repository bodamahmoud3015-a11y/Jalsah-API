package backend.JalsahApplication.Entity;


import backend.JalsahApplication.comon.BaseEntity;
import backend.JalsahApplication.comon.Enum.PaymentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_payments_doctor_post", columnList = "doctor_id, post_id"),
        @Index(name = "idx_payments_status_created", columnList = "status, created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Payment extends BaseEntity {

    @Column(name = "doctor_id", nullable = false, length = 36)
    private String doctorId;

    @Column(name = "post_id", nullable = false, length = 36)
    private String postId;

    @Column(nullable = false, length = 20)
    private String method;

    @Column(name = "sender_info", nullable = false, length = 100)
    private String senderInfo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    // stored file name only (never the full path or URL)
    @Column(name = "screenshot_file", nullable = false, length = 100)
    private String screenshotFile;

    @Column(name = "transfer_datetime", nullable = false)
    private Instant transferDatetime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "payment_verified", nullable = false)
    @Builder.Default
    private boolean paymentVerified = false;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "reviewed_by", length = 36)
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;
}
