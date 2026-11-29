package backend.JalsahApplication.Confing;


import backend.JalsahApplication.Reposotiry.AuditLogRepository;
import backend.JalsahApplication.Reposotiry.OtpVerificationRepository;
import backend.JalsahApplication.Reposotiry.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupJob {

    private final RefreshTokenRepository refreshTokenRepository;
    private final OtpVerificationRepository otpRepository;
    private final AuditLogRepository auditLogRepository;

    @Value("${app.audit.retention-days:180}")
    private long retentionDays;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void clean() {
        Instant now = Instant.now();
        int tokens = refreshTokenRepository.deleteExpired(now);
        int otps = otpRepository.deleteExpired(now);
        int audits = auditLogRepository.deleteOlderThan(now.minus(Duration.ofDays(retentionDays)));
        log.info("Cleanup: {} refresh tokens, {} otps, {} audit logs removed", tokens, otps, audits);
    }
}