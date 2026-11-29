package backend.JalsahApplication.Reposotiry;




import backend.JalsahApplication.Entity.DoctorCaseSelection;
import backend.JalsahApplication.comon.Enum.SelectionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DoctorCaseSelectionRepository extends JpaRepository<DoctorCaseSelection, String> {

    Optional<DoctorCaseSelection> findByPostIdAndDoctorId(String postId, String doctorId);

    boolean existsByPostIdAndStatus(String postId, SelectionStatus status);

    void deleteByPostId(String postId);

    Page<DoctorCaseSelection> findAllByDoctorId(String doctorId, Pageable pageable);

    List<DoctorCaseSelection> findTop100ByStatusAndLockedAtBefore(SelectionStatus status, Instant threshold);

    @Query("select s.status, count(s) from DoctorCaseSelection s where s.doctorId = :doctorId group by s.status")
    List<Object[]> countByStatusForDoctor(@Param("doctorId") String doctorId);

    @Query("select s from DoctorCaseSelection s "
            + "where s.doctorId = :doctorId and s.postId <> :excludePostId "
            + "and (s.status = :review or (s.status = :payment and s.lockedAt > :threshold)) "
            + "order by s.lockedAt desc")
    List<DoctorCaseSelection> findActiveByDoctor(@Param("doctorId") String doctorId,
                                                 @Param("excludePostId") String excludePostId,
                                                 @Param("review") SelectionStatus review,
                                                 @Param("payment") SelectionStatus payment,
                                                 @Param("threshold") Instant threshold);
}