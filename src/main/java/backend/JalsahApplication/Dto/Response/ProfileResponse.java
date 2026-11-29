package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;

public record ProfileResponse(
        @JsonProperty("user_id") String userId,
        String email,
        String role,
        String name,
        @JsonProperty("image_url") String imageUrl
) {
}
