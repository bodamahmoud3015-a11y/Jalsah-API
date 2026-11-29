package backend.JalsahApplication.Dto.Request;



import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SpecialtyRequest(

        @NotBlank(message = "اسم التخصص مطلوب")
        @Size(min = 2, max = 100, message = "اسم التخصص يجب أن يكون بين 2 و100 حرف")
        String name
) {
}
