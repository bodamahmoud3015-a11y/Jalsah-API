package backend.JalsahApplication.Reposotiry;


import backend.JalsahApplication.Entity.AppSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppSettingRepository extends JpaRepository<AppSetting, String> {

    Optional<AppSetting> findBySettingKey(String settingKey);
}
