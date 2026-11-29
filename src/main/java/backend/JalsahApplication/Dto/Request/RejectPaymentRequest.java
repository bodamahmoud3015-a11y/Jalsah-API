package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

public record RejectPaymentRequest(

        @Size(max = 500, message = "سبب الرفض طويل جداً")
        @JsonProperty("rejection_reason")
        String rejectionReason
) {
}
