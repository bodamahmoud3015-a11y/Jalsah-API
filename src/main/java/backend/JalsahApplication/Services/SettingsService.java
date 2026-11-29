package backend.JalsahApplication.Services;


import backend.JalsahApplication.Entity.AppSetting;
import backend.JalsahApplication.Reposotiry.AppSettingRepository;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private static final Pattern KEY = Pattern.compile("^[a-z0-9_]{1,100}$");
    private static final String COMMISSION_KEY = "commission_multiplier";

    private final AppSettingRepository repository;

    @Value("${app.payment.commission-multiplier:1}")
    private BigDecimal multiplier;

    @Transactional(readOnly = true)
    public Map<String, String> getAll() {
        Map<String, String> result = new LinkedHashMap<>();
        repository.findAll().forEach(s -> result.put(s.getSettingKey(), s.getSettingValue()));
        result.put(COMMISSION_KEY, multiplier.stripTrailingZeros().toPlainString());
        return result;
    }

    @Transactional
    public Map<String, String> upsert(String key, String value) {
        if (key == null || !KEY.matcher(key).matches() || COMMISSION_KEY.equals(key)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "اسم الإعداد غير صحيح");
        }
        AppSetting setting = repository.findBySettingKey(key)
                .orElseGet(() -> AppSetting.builder().settingKey(key).build());
        setting.setSettingValue(value.trim());
        repository.save(setting);
        return Map.of(key, setting.getSettingValue());
    }
}