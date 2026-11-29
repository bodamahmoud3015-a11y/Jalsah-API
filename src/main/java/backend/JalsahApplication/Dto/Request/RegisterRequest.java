package backend.JalsahApplication.Dto.Request;



import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "الاسم مطلوب")
        @Size(min = 3, max = 100, message = "الاسم يجب أن يكون بين 3 و100 حرف")
        @JsonProperty("user_name")
        String userName,

        @NotBlank(message = "البريد الإلكتروني مطلوب")
        @Email(message = "صيغة البريد الإلكتروني غير صحيحة")
        @Size(max = 255)
        String email,

        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "كلمة السر يجب أن تحتوي على حروف وأرقام (8 أحرف على الأقل)")
        String password
) {
}