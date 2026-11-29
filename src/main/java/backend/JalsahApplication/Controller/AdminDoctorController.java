package backend.JalsahApplication.Controller;

import backend.JalsahApplication.Dto.Request.DoctorStatusRequest;
import backend.JalsahApplication.Dto.Response.DoctorResponse;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Services.DoctorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/doctors")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Doctors")
public class AdminDoctorController {

    private final DoctorService service;

    @GetMapping
    public PageResponse<DoctorResponse> list(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size,
                                             @RequestParam(required = false) String active,
                                             @RequestParam(required = false, name = "q") String query) {
        return service.adminList(page, size, active, query);
    }

    @PatchMapping("/{userId}/status")
    public DoctorResponse changeStatus(@PathVariable String userId, @Valid @RequestBody DoctorStatusRequest request) {
        return service.changeStatus(userId, request.active());
    }
}