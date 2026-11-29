package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Response.DoctorFinanceResponse;
import backend.JalsahApplication.Dto.Response.FinanceStatsResponse;
import backend.JalsahApplication.Services.FinanceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequiredArgsConstructor
@Tag(name = "Finance")
public class FinanceController {

    private final FinanceService service;

    @GetMapping("/api/admin/finance/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public FinanceStatsResponse stats(Authentication auth, @RequestParam(defaultValue = "30") int days) {
        return service.overall(auth.getName(), days);
    }

    @GetMapping("/api/admin/finance/doctors/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorFinanceResponse doctor(Authentication auth, @PathVariable String userId) {
        return service.forDoctorAsAdmin(auth.getName(), userId);
    }

    @GetMapping("/api/finance/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorFinanceResponse me(Authentication auth) {
        return service.forMe(auth.getName());
    }
}
