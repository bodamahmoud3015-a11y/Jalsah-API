package backend.JalsahApplication.Dto.Request;



import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StatisticsRequest(

        @NotBlank(message = "النص مطلوب")
        @Size(max = 255, message = "النص طويل جداً")
        String statistics
) {
}
