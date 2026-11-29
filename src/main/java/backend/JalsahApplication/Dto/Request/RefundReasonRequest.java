package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefundReasonRequest(

        @NotBlank(message = "نص السبب مطلوب")
        @Size(max = 300, message = "السبب طويل جداً")
        @JsonProperty("reason_text")
        String reasonText
) {
}
