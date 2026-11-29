package backend.JalsahApplication.Dto.Request;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PostRequest(

        @NotBlank(message = "اسم المريض مطلوب")
        @Size(max = 150, message = "الاسم طويل جداً")
        String name,

        @NotBlank(message = "العنوان مطلوب")
        @Size(max = 500, message = "العنوان طويل جداً")
        String location,

        @Size(max = 1000, message = "الرابط طويل جداً")
        @JsonProperty("link_location")
        String linkLocation,

        @NotBlank(message = "رقم الهاتف مطلوب")
        @Pattern(regexp = "^\\+?[0-9\\s-]{6,20}$", message = "رقم الهاتف غير صحيح")
        String phone,

        @Pattern(regexp = "^(\\+?[0-9\\s-]{6,20})?$", message = "رقم الهاتف الآخر غير صحيح")
        @JsonProperty("another_phone")
        String anotherPhone,

        @NotNull(message = "السعر مطلوب")
        @DecimalMin(value = "0.0", message = "السعر لا يمكن أن يكون سالباً")
        @Digits(integer = 8, fraction = 2, message = "السعر غير صحيح")
        BigDecimal price,

        @Size(max = 20)
        String gender,

        @Size(max = 2000, message = "الوصف طويل جداً")
        String description,

        @NotNull(message = "العمر مطلوب")
        @Min(value = 0, message = "العمر غير صحيح")
        @Max(value = 150, message = "العمر غير صحيح")
        Integer age,

        @NotBlank(message = "نوع الحالة مطلوب")
        @Size(max = 255, message = "النص طويل جداً")
        String statistics,

        @DecimalMin(value = "0.0", message = "العمولة لا يمكن أن تكون سالبة")
        @Digits(integer = 8, fraction = 2, message = "العمولة غير صحيحة")
        BigDecimal commission,

        @Size(max = 20)
        @JsonProperty("required_doctor_gender")
        String requiredDoctorGender
) {
}