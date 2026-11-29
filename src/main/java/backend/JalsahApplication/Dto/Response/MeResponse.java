package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;

public record MeResponse(
        @JsonProperty("user_id") String userId,
        String email,
        String role,
        String status,
        @JsonProperty("email_verified") boolean emailVerified
) {
}
