package backend.JalsahApplication.Dto.Request;



import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "البريد الإلكتروني مطلوب")
        @Email(message = "صيغة البريد الإلكتروني غير صحيحة")
        @Size(max = 255)
        String email,

        @NotBlank(message = "كلمة السر مطلوبة")
        @Size(max = 72)
        String password
) {
}
