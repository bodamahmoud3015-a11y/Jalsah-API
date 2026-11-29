package backend.JalsahApplication.Dto.Request;



import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SettingRequest(

        @NotBlank(message = "القيمة مطلوبة")
        @Size(max = 500, message = "القيمة طويلة جداً")
        String value
) {
}
