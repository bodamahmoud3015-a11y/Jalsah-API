package backend.JalsahApplication.Controller;

import backend.JalsahApplication.Dto.Request.SettingRequest;
import backend.JalsahApplication.Services.SettingsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Tag(name = "Settings")
public class SettingsController {

    private final SettingsService service;

    @GetMapping("/api/settings")
    public Map<String, String> all() {
        return service.getAll();
    }

    @PutMapping("/api/admin/settings/{key}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> update(@PathVariable String key, @Valid @RequestBody SettingRequest request) {
        return service.upsert(key, request.value());
    }
}
