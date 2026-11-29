package backend.JalsahApplication.Controller;

import backend.JalsahApplication.Dto.Request.DiseaseRequest;
import backend.JalsahApplication.Dto.Request.SocialLinkRequest;
import backend.JalsahApplication.Dto.Response.DiseaseResponse;
import backend.JalsahApplication.Dto.Response.SocialLinkResponse;
import backend.JalsahApplication.Services.MiscService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Social links & Diseases")
public class MiscController {

    private final MiscService service;

    @GetMapping("/api/social-links")
    public List<SocialLinkResponse> links() {
        return service.links();
    }

    @PutMapping("/api/admin/social-links")
    @PreAuthorize("hasRole('ADMIN')")
    public SocialLinkResponse upsertLink(@Valid @RequestBody SocialLinkRequest request) {
        return service.upsertLink(request);
    }

    @DeleteMapping("/api/admin/social-links/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLink(@PathVariable String id) {
        service.deleteLink(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/diseases")
    public List<DiseaseResponse> diseases(@RequestParam(required = false, name = "q") String query) {
        return service.diseases(query);
    }

    @PostMapping("/api/admin/diseases")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DiseaseResponse> createDisease(@Valid @RequestBody DiseaseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDisease(request));
    }

    @PutMapping("/api/admin/diseases/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DiseaseResponse updateDisease(@PathVariable Long id, @Valid @RequestBody DiseaseRequest request) {
        return service.updateDisease(id, request);
    }

    @DeleteMapping("/api/admin/diseases/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteDisease(@PathVariable Long id) {
        service.deleteDisease(id);
        return ResponseEntity.noContent().build();
    }
}
