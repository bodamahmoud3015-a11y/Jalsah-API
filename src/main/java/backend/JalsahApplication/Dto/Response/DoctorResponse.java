package backend.JalsahApplication.Dto.Response;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

public record DoctorResponse(
        String id,
        @JsonProperty("id_user")
        String idUser,
        @JsonProperty("full_name")
        String fullName,
        String image,
        String phone,
        String email,
        String gender,
        Integer age,
        String address,
        String active,
        @JsonProperty("data_of_creation")
        Instant dataOfCreation,
        List<String> specialty
) {
}
