package backend.JalsahApplication.Reposotiry;


import backend.JalsahApplication.Entity.Payment;
import backend.JalsahApplication.comon.Enum.PaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Payment p where p.id = :id")
    Optional<Payment> findByIdForUpdate(@Param("id") String id);

    Optional<Payment> findFirstByDoctorIdAndPostIdOrderByCreatedAtDesc(String doctorId, String postId);

    Optional<Payment> findFirstByDoctorIdAndPostIdAndStatusOrderByCreatedAtDesc(String doctorId, String postId, PaymentStatus status);

    List<Payment> findAllByDoctorIdAndPostIdIn(String doctorId, Collection<String> postIds);

    List<Payment> findAllByPostIdInAndStatus(Collection<String> postIds, PaymentStatus status);

    List<Payment> findAllByStatusAndCreatedAtAfter(PaymentStatus status, Instant after);

    List<Payment> findAllByDoctorIdAndStatusAndCreatedAtAfter(String doctorId, PaymentStatus status, Instant after);

    List<Payment> findTop20ByStatusOrderByCreatedAtDesc(PaymentStatus status);

    List<Payment> findTop50ByDoctorIdOrderByCreatedAtDesc(String doctorId);

    @Query("select p.status, coalesce(sum(p.amount), 0), count(p) from Payment p group by p.status")
    List<Object[]> totalsByStatus();

    @Query("select p.status, coalesce(sum(p.amount), 0), count(p) from Payment p "
            + "where p.doctorId = :doctorId group by p.status")
    List<Object[]> totalsByStatusForDoctor(@Param("doctorId") String doctorId);

    @Query("select p from Payment p where p.status in :statuses "
            + "and (:q = '%' or exists (select d.id from DoctorInfo d where d.user.id = p.doctorId "
            + "and (lower(d.fullName) like :q or lower(d.email) like :q)))")
    Page<Payment> search(@Param("statuses") Collection<PaymentStatus> statuses,
                         @Param("q") String q,
                         Pageable pageable);
}
