package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record BookingResponse(
        String id,
        @JsonProperty("post_id") String postId,
        @JsonProperty("doctor_id") String doctorId,
        @JsonProperty("is_booked") boolean booked,
        String price,
        String status,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("expires_at") Instant expiresAt,
        PostResponse postes
) {
}