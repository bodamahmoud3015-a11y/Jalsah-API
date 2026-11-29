package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record PaymentResponse(
        String id,
        @JsonProperty("doctor_id")
        String doctorId,
        @JsonProperty("post_id")
        String postId,
        String method,
        @JsonProperty("sender_info")
        String senderInfo,
        String amount,
        @JsonProperty("screenshot_url")
        String screenshotUrl,
        @JsonProperty("transfer_datetime")
        Instant transferDatetime,
        String status,
        @JsonProperty("payment_verified")
        boolean paymentVerified,
        @JsonProperty("rejection_reason")
        String rejectionReason,
        @JsonProperty("created_at")
        Instant createdAt,
        PostResponse postes,
        @JsonProperty("doctor_info")
        DoctorSummaryResponse doctorInfo
) {
}
