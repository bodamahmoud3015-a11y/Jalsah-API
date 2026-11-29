package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Map;

public record NotificationResponse(
        String id,
        @JsonProperty("user_id")
        String userId,
        String title,
        String body,
        String type,
        @JsonProperty("is_read")
        boolean read,
        @JsonProperty("is_critical")
        boolean critical,
        @JsonProperty("sent_at")
        Instant sentAt,
        @JsonProperty("extra_data")
        Map<String, String> extraData
) {
}
