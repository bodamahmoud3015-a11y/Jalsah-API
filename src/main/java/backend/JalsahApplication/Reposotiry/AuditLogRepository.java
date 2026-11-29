package backend.JalsahApplication.Reposotiry;



import backend.JalsahApplication.Entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface AuditLogRepository extends JpaRepository<AuditLog, String> {

    @Query("select a from AuditLog a where (:actorId = '' or a.actorId = :actorId) "
            + "and (:action = '' or a.action = :action) and (:onlyFailed = false or a.success = false)")
    Page<AuditLog> search(@Param("actorId") String actorId,
                          @Param("action") String action,
                          @Param("onlyFailed") boolean onlyFailed,
                          Pageable pageable);

    @Modifying
    @Query("delete from AuditLog a where a.createdAt < :before")
    int deleteOlderThan(@Param("before") Instant before);
}
