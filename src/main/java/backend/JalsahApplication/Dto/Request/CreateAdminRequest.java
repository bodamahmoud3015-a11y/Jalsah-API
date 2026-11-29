package backend.JalsahApplication.Dto.Request;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAdminRequest(

        @NotBlank(message = "الاسم مطلوب")
        @Size(min = 3, max = 100, message = "الاسم يجب أن يكون بين 3 و100 حرف")
        String username,

        @NotBlank(message = "البريد الإلكتروني مطلوب")
        @Email(message = "صيغة البريد الإلكتروني غير صحيحة")
        @Size(max = 255)
        String email,

        @NotBlank(message = "كلمة السر مطلوبة")
        @Size(min = 8, max = 72, message = "كلمة السر يجب أن تكون بين 8 و72 حرف")
        String password
) {
}
