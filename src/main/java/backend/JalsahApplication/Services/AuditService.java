package backend.JalsahApplication.Services;


import backend.JalsahApplication.Entity.AuditLog;
import backend.JalsahApplication.Reposotiry.AuditLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Service
public class AuditService {

    private final AuditLogRepository repository;
    private final TransactionTemplate requiresNew;

    public AuditService(AuditLogRepository repository, PlatformTransactionManager txManager) {
        this.repository = repository;
        this.requiresNew = new TransactionTemplate(txManager);
        this.requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /** Auth events where the actor is known explicitly (login, reset, ...). Never pass passwords or tokens in details. */
    public void recordAuth(String action, String email, String userId, boolean success, String details) {
        write(action, userId, email, null, null, null, success, details);
    }

    /** Called by AuditFilter for every write request and every 403. */
    public void recordRequest(String method, String uri, int status) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actorId = (auth != null && auth.isAuthenticated()) ? auth.getName() : null;
        String role = null;
        if (auth != null) {
            role = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority)
                    .findFirst().map(a -> a.replace("ROLE_", "")).orElse(null);
        }
        String action = status == 403 ? "ACCESS_DENIED" : "API_WRITE";
        write(action, actorId, null, role, null, null, status < 400, method + " " + uri + " -> " + status);
    }

    private void write(String action, String actorId, String email, String role,
                       String entityType, String entityId, boolean success, String details) {
        try {
            String ip = null;
            String ua = null;
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                HttpServletRequest req = attrs.getRequest();
                ip = req.getRemoteAddr();
                ua = cut(req.getHeader("User-Agent"), 255);
            }
            AuditLog entry = AuditLog.builder()
                    .actorId(actorId).actorEmail(cut(email, 255)).actorRole(role)
                    .action(action).entityType(entityType).entityId(entityId)
                    .success(success).details(cut(details, 500))
                    .ipAddress(cut(ip, 64)).userAgent(ua)
                    .build();
            requiresNew.executeWithoutResult(status -> repository.save(entry));
        } catch (Exception e) {
            log.error("Audit write failed ({}): {}", action, e.getMessage());   // auditing must never break the request
        }
    }

    private static String cut(String s, int max) {
        return (s == null || s.length() <= max) ? s : s.substring(0, max);
    }
}
