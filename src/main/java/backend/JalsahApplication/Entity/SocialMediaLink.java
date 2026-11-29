package backend.JalsahApplication.Entity;


import backend.JalsahApplication.comon.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "social_media_links")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SocialMediaLink extends BaseEntity {

    @Column(name = "platform_name", nullable = false, unique = true, length = 100)
    private String platformName;

    @Column(nullable = false, length = 500)
    private String url;
}
