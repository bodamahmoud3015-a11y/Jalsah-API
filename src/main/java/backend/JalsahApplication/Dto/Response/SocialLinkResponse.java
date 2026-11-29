package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record SocialLinkResponse(
        String id,
        @JsonProperty("platform_name") String platformName,
        String url,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("updated_at") Instant updatedAt
) {
}
