package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;

public record RefundStatusResponse(
        String status,
        @JsonProperty("refund_screenshot_url")
        String refundScreenshotUrl,
        @JsonProperty("admin_notes")
        String adminNotes
) {
}
