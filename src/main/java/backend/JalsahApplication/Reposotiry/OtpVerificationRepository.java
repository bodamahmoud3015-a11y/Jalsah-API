package backend.JalsahApplication.Reposotiry;


import backend.JalsahApplication.Entity.OtpVerification;
import backend.JalsahApplication.comon.Enum.OtpPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, String> {

    Optional<OtpVerification> findByEmailAndPurpose(String email, OtpPurpose purpose);

    @Modifying
    @Query("delete from OtpVerification o where o.expiresAt < :now")
    int deleteExpired(@Param("now") Instant now);
}
