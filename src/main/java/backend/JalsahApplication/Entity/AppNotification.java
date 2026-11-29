package backend.JalsahApplication.Entity;



import backend.JalsahApplication.comon.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.BatchSize;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notifications_user_sent", columnList = "user_id, sent_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AppNotification extends BaseEntity {

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 1000)
    private String body;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(name = "is_read", nullable = false)
    private boolean seen;

    @Column(name = "is_critical", nullable = false)
    private boolean critical;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "notification_extra", joinColumns = @JoinColumn(name = "notification_id"))
    @MapKeyColumn(name = "k", length = 50)
    @Column(name = "v", length = 1000)
    @BatchSize(size = 50)
    @Builder.Default
    private Map<String, String> extraData = new HashMap<>();
}
