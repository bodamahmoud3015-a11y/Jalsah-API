package backend.JalsahApplication.Dto.Request;



import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VerifyOtpRequest(

        @NotBlank(message = "البريد الإلكتروني مطلوب")
        @Email(message = "صيغة البريد الإلكتروني غير صحيحة")
        @Size(max = 255)
        String email,

        @NotBlank(message = "رمز التحقق مطلوب")
        @Pattern(regexp = "\\d{6}", message = "رمز التحقق يتكون من 6 أرقام")
        String otp
) {
}
