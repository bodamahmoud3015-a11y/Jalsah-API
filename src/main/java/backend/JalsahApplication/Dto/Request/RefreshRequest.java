package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshRequest(

        @NotBlank(message = "refresh token مطلوب")
        @Size(max = 200)
        @JsonProperty("refresh_token")
        String refreshToken
) {
}
