package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Response.AuditLogResponse;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Entity.AuditLog;
import backend.JalsahApplication.Reposotiry.AuditLogRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Audit")
public class AdminAuditController {

    private final AuditLogRepository repository;

    @GetMapping
    public PageResponse<AuditLogResponse> list(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "50") int size,
                                               @RequestParam(name = "actor_id", defaultValue = "") String actorId,
                                               @RequestParam(defaultValue = "") String action,
                                               @RequestParam(name = "only_failed", defaultValue = "false") boolean onlyFailed) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Order.desc("createdAt")));
        return PageResponse.from(repository.search(actorId.trim(), action.trim(), onlyFailed, pageable)
                .map(this::toResponse));
    }

    private AuditLogResponse toResponse(AuditLog a) {
        return new AuditLogResponse(a.getId(), a.getActorId(), a.getActorEmail(), a.getActorRole(), a.getAction(),
                a.getEntityType(), a.getEntityId(), a.isSuccess(), a.getDetails(),
                a.getIpAddress(), a.getUserAgent(), a.getCreatedAt());
    }
}
