package backend.JalsahApplication.Entity;

import backend.JalsahApplication.comon.BaseEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "postes", indexes = {
        @Index(name = "idx_postes_created_by", columnList = "created_by"),
        @Index(name = "idx_postes_booked_created", columnList = "is_booked, created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Post extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 500)
    private String location;

    @Column(name = "link_location", length = 1000)
    private String linkLocation;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(name = "another_phone", length = 30)
    private String anotherPhone;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(precision = 10, scale = 2)
    private BigDecimal commission;

    @Column(length = 20)
    private String gender;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false, length = 255)
    private String statistics;

    @Column(name = "required_doctor_gender", length = 20)
    private String requiredDoctorGender;

    @Column(name = "created_by", nullable = false, length = 36)
    private String createdBy;

    @Column(name = "is_booked", nullable = false)
    @Builder.Default
    private boolean booked = false;

    @Column(name = "booked_by", length = 36)
    private String bookedBy;

    @Column(name = "book_date")
    private Instant bookDate;

    @Column(name = "locked_by", length = 36)
    private String lockedBy;

    @Column(name = "locked_at")
    private Instant lockedAt;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "post_rejected_doctors", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "doctor_id", length = 36)
    @BatchSize(size = 50)
    @Builder.Default
    private List<String> rejectedDoctors = new ArrayList<>();
}