package backend.JalsahApplication.Services;


import backend.JalsahApplication.Entity.RefreshToken;
import backend.JalsahApplication.Entity.User;
import backend.JalsahApplication.Reposotiry.RefreshTokenRepository;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import backend.JalsahApplication.comon.util.CryptoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    public record Rotated(User user, String refreshToken) {
    }

    private final RefreshTokenRepository repository;

    private final AuditService audit;

    @Value("${app.jwt.refresh-ttl-days}")
    private long refreshTtlDays;

    @Transactional
    public String issue(User user) {
        String raw = CryptoUtil.randomToken(48);
        repository.save(RefreshToken.builder()
                .user(user)
                .tokenHash(CryptoUtil.sha256Hex(raw))
                .expiresAt(Instant.now().plus(Duration.ofDays(refreshTtlDays)))
                .build());
        return raw;
    }

    @Transactional(noRollbackFor = ApiException.class)
    public Rotated rotate(String rawToken) {
        RefreshToken token = repository.findByTokenHash(CryptoUtil.sha256Hex(rawToken))
                .orElseThrow(() -> new ApiException(ErrorCode.TOKEN_INVALID));

        if (token.isRevoked()) {
            repository.revokeAllByUserId(token.getUser().getId());
            audit.recordAuth("REFRESH_TOKEN_REUSE", null, token.getUser().getId(), false,
                    "revoked token reused - all sessions revoked");
            throw new ApiException(ErrorCode.TOKEN_INVALID);
        }

        token.setRevoked(true);
        repository.save(token);
        User user = token.getUser();
        return new Rotated(user, issue(user));
    }

    @Transactional
    public void revokeAll(String userId) {
        repository.revokeAllByUserId(userId);
    }
}