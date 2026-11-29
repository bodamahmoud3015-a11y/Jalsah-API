package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;


import java.time.Instant;

public record MyBookingResponse(
        String id,
        @JsonProperty("post_id")
        String postId,
        @JsonProperty("doctor_id")
        String doctorId,
        @JsonProperty("is_booked")
        boolean booked,
        String price,
        String status,
        @JsonProperty("created_at")
        Instant createdAt,
        @JsonProperty("expires_at")
        Instant expiresAt,
        PostResponse postes,
        @JsonProperty("payment_status")
        String paymentStatus,
        @JsonProperty("payment_rejection_reason")
        String paymentRejectionReason,
        PaymentResponse payment,
        @JsonProperty("refund_status")
        String refundStatus,
        @JsonProperty("refund_screenshot_url")
        String refundScreenshotUrl,
        @JsonProperty("refund_created_at")
        Instant refundCreatedAt,
        @JsonProperty("refund_admin_notes")
        String refundAdminNotes
) {
}
