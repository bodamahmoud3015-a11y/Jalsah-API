package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record RefundReasonResponse(
        String id,
        @JsonProperty("reason_text")
        String reasonText,
        @JsonProperty("created_at")
        Instant createdAt
) {
}
