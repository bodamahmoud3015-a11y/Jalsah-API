package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;

public record DoctorSummaryResponse(
        String id,
        @JsonProperty("id_user")
        String idUser,
        @JsonProperty("full_name")
        String fullName,
        String email,
        String phone,
        String image,
        String gender
) {
}
