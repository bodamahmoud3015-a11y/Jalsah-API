package backend.JalsahApplication.Dto.Request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DiseaseRequest(

        @NotBlank(message = "اسم المرض مطلوب")
        @Size(max = 150, message = "الاسم طويل جداً")
        String name,

        @Size(max = 1000, message = "الوصف طويل جداً")
        String description
) {
}