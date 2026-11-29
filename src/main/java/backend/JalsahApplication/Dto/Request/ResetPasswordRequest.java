package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(

        @NotBlank(message = "البريد الإلكتروني مطلوب")
        @Email(message = "صيغة البريد الإلكتروني غير صحيحة")
        @Size(max = 255)
        String email,

        @NotBlank(message = "رمز التحقق مطلوب")
        @Pattern(regexp = "\\d{6}", message = "رمز التحقق يتكون من 6 أرقام")
        String otp,

        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "كلمة السر يجب أن تحتوي على حروف وأرقام (8 أحرف على الأقل)")
        String newPassword
) {
}
