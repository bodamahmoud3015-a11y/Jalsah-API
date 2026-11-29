package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;


import java.math.BigDecimal;
import java.time.Instant;

public record RefundResponse(
        String id,
        @JsonProperty("created_at")
        Instant createdAt,
        @JsonProperty("post_id")
        String postId,
        @JsonProperty("doctor_id")
        String doctorId,
        @JsonProperty("refund_method")
        String refundMethod,
        @JsonProperty("refund_target")
        String refundTarget,
        String reason,
        String status,
        @JsonProperty("admin_notes")
        String adminNotes,
        @JsonProperty("refund_screenshot_url")
        String refundScreenshotUrl,
        @JsonProperty("refund_amount")
        BigDecimal refundAmount,
        @JsonProperty("doctor_name")
        String doctorName,
        @JsonProperty("doctor_phone")
        String doctorPhone,
        @JsonProperty("case_name")
        String caseName,
        PostResponse postes,
        PaymentInfo payment
) {
    public record PaymentInfo(
            String method,
            BigDecimal amount,
            @JsonProperty("sender_info")
            String senderInfo,
            @JsonProperty("transfer_datetime")
            Instant transferDatetime
    ) {
    }
}
