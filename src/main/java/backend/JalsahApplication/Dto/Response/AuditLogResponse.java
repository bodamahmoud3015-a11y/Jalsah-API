package backend.JalsahApplication.Dto.Response;



import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record AuditLogResponse(
        String id,
        @JsonProperty("actor_id") String actorId,
        @JsonProperty("actor_email") String actorEmail,
        @JsonProperty("actor_role") String actorRole,
        String action,
        @JsonProperty("entity_type") String entityType,
        @JsonProperty("entity_id") String entityId,
        boolean success,
        String details,
        @JsonProperty("ip_address") String ipAddress,
        @JsonProperty("user_agent") String userAgent,
        @JsonProperty("created_at") Instant createdAt
) {
}