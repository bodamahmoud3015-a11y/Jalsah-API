package backend.JalsahApplication.Dto.Request;


import jakarta.validation.constraints.NotBlank;

public record DoctorStatusRequest(

        @NotBlank(message = "الحالة مطلوبة")
        String active
) {
}
