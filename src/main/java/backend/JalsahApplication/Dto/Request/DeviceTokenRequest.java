package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DeviceTokenRequest(

        @NotBlank(message = "device token مطلوب")
        @Size(max = 512)
        @JsonProperty("device_token")
        String deviceToken
) {
}