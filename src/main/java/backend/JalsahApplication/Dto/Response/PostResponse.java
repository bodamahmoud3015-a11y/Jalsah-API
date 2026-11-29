package backend.JalsahApplication.Dto.Response;



import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

public record PostResponse(
        String id,
        String name,
        String location,
        @JsonProperty("link_location")
        String linkLocation,
        String phone,
        @JsonProperty("another_phone")
        String anotherPhone,
        String price,
        String gender,
        String description,
        Integer age,
        String statistics,
        @JsonProperty("data_of_creation")
        Instant dataOfCreation,
        @JsonProperty("book_date")
        Instant bookDate,
        String commission,
        @JsonProperty("created_by")
        String createdBy,
        @JsonProperty("required_doctor_gender")
        String requiredDoctorGender,
        @JsonProperty("is_booked")
        boolean booked,
        @JsonProperty("booked_by")
        String bookedBy,
        @JsonProperty("locked_by")
        String lockedBy,
        @JsonProperty("locked_at")
        Instant lockedAt,
        @JsonProperty("rejected_doctors")
        List<String> rejectedDoctors
) {
}
