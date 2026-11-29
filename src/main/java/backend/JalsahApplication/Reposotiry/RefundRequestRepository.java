package backend.JalsahApplication.Reposotiry;


import backend.JalsahApplication.Dto.Request.RefundRequest;
import backend.JalsahApplication.comon.Enum.RefundStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RefundRequestRepository extends JpaRepository<RefundRequest, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from RefundRequest r where r.id = :id")
    Optional<RefundRequest> findByIdForUpdate(@Param("id") String id);

    Optional<RefundRequest> findFirstByPostIdAndDoctorIdOrderByCreatedAtDesc(String postId, String doctorId);

    boolean existsByPostIdAndDoctorIdAndStatusIn(String postId, String doctorId, Collection<RefundStatus> statuses);

    long countByPostIdAndDoctorId(String postId, String doctorId);

    List<RefundRequest> findAllByDoctorIdAndPostIdIn(String doctorId, Collection<String> postIds);

    List<RefundRequest> findAllByStatusAndCreatedAtAfter(RefundStatus status, Instant after);

    List<RefundRequest> findTop20ByStatusOrderByCreatedAtDesc(RefundStatus status);

    List<RefundRequest> findTop50ByDoctorIdOrderByCreatedAtDesc(String doctorId);

    @Modifying
    @Query("delete from RefundRequest r where r.postId = :postId and r.doctorId = :doctorId and r.status = :status")
    int deletePending(@Param("postId") String postId, @Param("doctorId") String doctorId,
                      @Param("status") RefundStatus status);

    @Query("select r.status, coalesce(sum(r.refundAmount), 0), count(r) from RefundRequest r group by r.status")
    List<Object[]> totalsByStatus();

    @Query("select r.status, coalesce(sum(r.refundAmount), 0), count(r) from RefundRequest r "
            + "where r.doctorId = :doctorId group by r.status")
    List<Object[]> totalsByStatusForDoctor(@Param("doctorId") String doctorId);

    @Query("select r from RefundRequest r where r.status in :statuses "
            + "and (:q = '%' or exists (select d.id from DoctorInfo d where d.user.id = r.doctorId "
            + "and (lower(d.fullName) like :q or lower(d.email) like :q)))")
    Page<RefundRequest> search(@Param("statuses") Collection<RefundStatus> statuses,
                               @Param("q") String q,
                               Pageable pageable);
}