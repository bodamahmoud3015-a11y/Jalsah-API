package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRefundRequest(

        @NotBlank(message = "رقم الحالة مطلوب")
        @JsonProperty("post_id")
        String postId,

        @NotBlank(message = "سبب الاسترداد مطلوب")
        @Size(max = 500, message = "السبب طويل جداً")
        String reason,

        @NotBlank(message = "طريقة الاسترداد مطلوبة")
        @JsonProperty("refund_method")
        String refundMethod,

        @NotBlank(message = "بيانات الاستلام مطلوبة")
        @Size(max = 100)
        @JsonProperty("refund_target")
        String refundTarget
) {
}
