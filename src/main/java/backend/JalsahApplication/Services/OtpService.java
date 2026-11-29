package backend.JalsahApplication.Services;

import backend.JalsahApplication.Entity.OtpVerification;
import backend.JalsahApplication.Reposotiry.OtpVerificationRepository;
import backend.JalsahApplication.comon.Enum.OtpPurpose;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import backend.JalsahApplication.comon.util.CryptoUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class OtpService {

    private static final int OTP_LENGTH = 6;
    private static final int MAX_ATTEMPTS = 5;
    private static final Duration TTL = Duration.ofMinutes(10);
    private static final Duration COOLDOWN = Duration.ofSeconds(60);

    private final OtpVerificationRepository repository;
    private final MailService mailService;
    private final String secret;

    public OtpService(OtpVerificationRepository repository,
                      MailService mailService,
                      @Value("${app.jwt.secret}") String secret) {
        this.repository = repository;
        this.mailService = mailService;
        this.secret = secret;
    }

    @Transactional(readOnly = true)
    public boolean isOnCooldown(String email, OtpPurpose purpose) {
        return repository.findByEmailAndPurpose(email, purpose)
                .map(o -> o.getSentAt().plus(COOLDOWN).isAfter(Instant.now()))
                .orElse(false);
    }

    @Transactional
    public void sendOtp(String email, OtpPurpose purpose) {
        Instant now = Instant.now();
        OtpVerification otp = repository.findByEmailAndPurpose(email, purpose).orElse(null);

        if (otp != null && otp.getSentAt().plus(COOLDOWN).isAfter(now)) {
            throw new ApiException(ErrorCode.OTP_COOLDOWN);
        }
        if (otp == null) {
            otp = OtpVerification.builder().email(email).purpose(purpose).build();
        }

        String code = CryptoUtil.randomDigits(OTP_LENGTH);
        otp.setCodeHash(hash(email, purpose, code));
        otp.setAttempts(0);
        otp.setSentAt(now);
        otp.setExpiresAt(now.plus(TTL));
        repository.save(otp);

        mailService.sendOtp(email, code, purpose);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public void verifyOtp(String email, OtpPurpose purpose, String code) {
        OtpVerification otp = repository.findByEmailAndPurpose(email, purpose)
                .orElseThrow(() -> new ApiException(ErrorCode.OTP_INVALID));

        if (otp.getExpiresAt().isBefore(Instant.now())) {
            repository.delete(otp);
            throw new ApiException(ErrorCode.OTP_EXPIRED);
        }
        if (otp.getAttempts() >= MAX_ATTEMPTS) {
            repository.delete(otp);
            throw new ApiException(ErrorCode.OTP_TOO_MANY_ATTEMPTS);
        }

        if (!CryptoUtil.constantTimeEquals(otp.getCodeHash(), hash(email, purpose, code))) {
            otp.setAttempts(otp.getAttempts() + 1);
            if (otp.getAttempts() >= MAX_ATTEMPTS) {
                repository.delete(otp);
                throw new ApiException(ErrorCode.OTP_TOO_MANY_ATTEMPTS);
            }
            repository.save(otp);
            throw new ApiException(ErrorCode.OTP_INVALID);
        }

        repository.delete(otp);
    }

    private String hash(String email, OtpPurpose purpose, String code) {
        return CryptoUtil.hmacSha256Hex(secret, email + "|" + purpose.name() + "|" + code);
    }
}