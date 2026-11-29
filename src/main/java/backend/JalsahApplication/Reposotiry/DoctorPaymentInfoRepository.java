package backend.JalsahApplication.Reposotiry;


import backend.JalsahApplication.Entity.DoctorPaymentInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DoctorPaymentInfoRepository extends JpaRepository<DoctorPaymentInfo, String> {

    Optional<DoctorPaymentInfo> findByDoctorId(String doctorId);
}