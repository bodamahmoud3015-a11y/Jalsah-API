package backend.JalsahApplication.Entity;

import backend.JalsahApplication.comon.BaseEntity;
import backend.JalsahApplication.comon.Enum.SelectionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "doctor_case_selections",
        uniqueConstraints = @UniqueConstraint(name = "uk_selection_post_doctor", columnNames = {"post_id", "doctor_id"}),
        indexes = {
                @Index(name = "idx_selection_doctor", columnList = "doctor_id"),
                @Index(name = "idx_selection_status_locked", columnList = "status, locked_at")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DoctorCaseSelection extends BaseEntity {

    @Column(name = "post_id", nullable = false, length = 36)
    private String postId;

    // users.id of the doctor
    @Column(name = "doctor_id", nullable = false, length = 36)
    private String doctorId;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SelectionStatus status;

    @Column(name = "is_booked", nullable = false)
    private boolean booked;

    @Column(name = "locked_at")
    private Instant lockedAt;
}