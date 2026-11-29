package backend.JalsahApplication.Entity;


import backend.JalsahApplication.comon.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "doctor_payment_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DoctorPaymentInfo extends BaseEntity {

    @Column(name = "doctor_id", nullable = false, unique = true, length = 36)
    private String doctorId;

    @Column(name = "vodafone_number", length = 30)
    private String vodafoneNumber;

    @Column(name = "instapay_username", length = 100)
    private String instapayUsername;
}
