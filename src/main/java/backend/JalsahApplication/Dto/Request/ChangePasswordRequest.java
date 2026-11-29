package backend.JalsahApplication.Dto.Request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(

        @NotBlank(message = "كلمة السر الحالية مطلوبة")
        @Size(max = 72)
        @JsonProperty("old_password")
        String oldPassword,

        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
                message = "كلمة السر يجب أن تحتوي على حروف وأرقام (8 أحرف على الأقل)")
        String newPassword
) {
}
