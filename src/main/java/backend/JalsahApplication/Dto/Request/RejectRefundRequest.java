package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

public record RejectRefundRequest(

        @Size(max = 500, message = "الملاحظات طويلة جداً")
        @JsonProperty("admin_notes")
        String adminNotes
) {
}
