package backend.JalsahApplication.Reposotiry;


import backend.JalsahApplication.Entity.Post;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, String> {

    Page<Post> findAllByCreatedBy(String createdBy, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Post p where p.id = :id")
    Optional<Post> findByIdForUpdate(@Param("id") String id);

    @Query(value = "select count(*) from post_rejected_doctors where doctor_id = :doctorId", nativeQuery = true)
    long countRejectionsByDoctor(@Param("doctorId") String doctorId);

    @Query(value = "select count(*) from (select post_id from post_rejected_doctors "
            + "where doctor_id = :doctorId group by post_id having count(*) >= :max) t", nativeQuery = true)
    long countRestrictedPostsByDoctor(@Param("doctorId") String doctorId, @Param("max") int max);
}