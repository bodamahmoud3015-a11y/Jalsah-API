package backend.JalsahApplication.Reposotiry;


import backend.JalsahApplication.Entity.SocialMediaLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SocialMediaLinkRepository extends JpaRepository<SocialMediaLink, String> {

    List<SocialMediaLink> findAllByOrderByPlatformNameAsc();

    Optional<SocialMediaLink> findByPlatformNameIgnoreCase(String platformName);
}
