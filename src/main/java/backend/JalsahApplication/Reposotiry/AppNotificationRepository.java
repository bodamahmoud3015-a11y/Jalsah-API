package backend.JalsahApplication.Reposotiry;


import backend.JalsahApplication.Entity.AppNotification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppNotificationRepository extends JpaRepository<AppNotification, String> {

    Page<AppNotification> findAllByUserId(String userId, Pageable pageable);

    Optional<AppNotification> findByIdAndUserId(String id, String userId);

    long countByUserIdAndSeenFalse(String userId);

    @Modifying
    @Query("update AppNotification n set n.seen = true where n.userId = :userId and n.seen = false")
    int markAllSeen(@Param("userId") String userId);
}
