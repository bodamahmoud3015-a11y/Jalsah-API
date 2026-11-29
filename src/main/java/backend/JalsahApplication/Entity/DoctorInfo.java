package backend.JalsahApplication.Entity;


import backend.JalsahApplication.comon.BaseEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "doctor_info", indexes = {
        @Index(name = "idx_doctor_info_active", columnList = "active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DoctorInfo extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_user", nullable = false, unique = true)
    private User user;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(length = 500)
    private String image;

    @Column(length = 30)
    private String phone;

    @Column(length = 255)
    private String email;

    @Column(name = "device_token", length = 512)
    private String deviceToken;

    @Column(length = 20)
    private String gender;

    private Integer age;

    @Column(length = 500)
    private String address;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String active = "pending";

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "doctor_specialties",
            joinColumns = @JoinColumn(name = "doctor_id"))
    @Column(name = "specialty", length = 100)
    @Builder.Default
    private List<String> specialty = new ArrayList<>();
}