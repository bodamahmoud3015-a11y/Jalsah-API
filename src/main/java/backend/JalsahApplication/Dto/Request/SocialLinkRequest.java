package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SocialLinkRequest(

        @NotBlank(message = "اسم المنصة مطلوب")
        @Size(min = 2, max = 100, message = "اسم المنصة غير صحيح")
        @JsonProperty("platform_name")
        String platformName,

        @NotBlank(message = "الرابط مطلوب")
        @Pattern(regexp = "^https?://[^\\s]{3,480}$", message = "الرابط يجب أن يبدأ بـ http:// أو https://")
        String url
) {
}