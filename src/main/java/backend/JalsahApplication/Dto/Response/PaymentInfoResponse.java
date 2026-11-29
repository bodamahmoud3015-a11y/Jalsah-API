package backend.JalsahApplication.Dto.Response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PaymentInfoResponse(
        @JsonProperty("doctor_id")
        String doctorId,
        @JsonProperty("vodafone_number")
        String vodafoneNumber,
        @JsonProperty("instapay_username")
        String instapayUsername
) {
}
