package backend.JalsahApplication.Services;

import backend.JalsahApplication.Dto.Request.*;
import backend.JalsahApplication.Dto.Response.AuthResponse;
import backend.JalsahApplication.Dto.Response.MessageResponse;
import backend.JalsahApplication.Entity.DoctorInfo;
import backend.JalsahApplication.Entity.User;
import backend.JalsahApplication.Reposotiry.DoctorInfoRepository;
import backend.JalsahApplication.Reposotiry.UserRepository;
import backend.JalsahApplication.comon.Enum.OtpPurpose;
import backend.JalsahApplication.comon.Enum.Role;
import backend.JalsahApplication.comon.Enum.UserStatus;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private static final String OTP_SENT = "تم إرسال رمز التحقق إلى بريدك الإلكتروني";
    private static final String OTP_IF_EXISTS = "إذا كان البريد مسجلاً سيصلك رمز التحقق خلال لحظات";

    private final UserRepository userRepository;
    private final DoctorInfoRepository doctorInfoRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final RefreshTokenService refreshTokenService;
    private final AuthTokenFactory tokenFactory;

    private final AuditService audit;

    private volatile String dummyHash;

    private String dummyHash() {
        if (dummyHash == null) {
            dummyHash = passwordEncoder.encode("dummy-password-for-timing");
        }
        return dummyHash;
    }

    @Transactional
    public MessageResponse registerDoctor(RegisterRequest req) {
        String email = normalize(req.email());
        String name = req.userName().trim();
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null) {
            if (user.isEmailVerified() || user.getRole() != Role.DOCTOR) {
                throw new ApiException(ErrorCode.EMAIL_ALREADY_EXISTS);
            }
            user.setPasswordHash(passwordEncoder.encode(req.password()));
            userRepository.save(user);
            doctorInfoRepository.findByUserId(user.getId()).ifPresent(d -> {
                d.setFullName(name);
                doctorInfoRepository.save(d);
            });
        } else {
            user = userRepository.save(User.builder()
                    .email(email)
                    .passwordHash(passwordEncoder.encode(req.password()))
                    .role(Role.DOCTOR)
                    .status(UserStatus.PENDING)
                    .emailVerified(false)
                    .build());
            doctorInfoRepository.save(DoctorInfo.builder()
                    .user(user)
                    .fullName(name)
                    .email(email)
                    .active("pending")
                    .build());
        }

        otpService.sendOtp(email, OtpPurpose.SIGNUP);
        return new MessageResponse(OTP_SENT);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse verifyEmail(VerifyOtpRequest req) {
        String email = normalize(req.email());
        otpService.verifyOtp(email, OtpPurpose.SIGNUP, req.otp());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(ErrorCode.OTP_INVALID));
        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new ApiException(ErrorCode.ACCOUNT_BLOCKED);
        }
        user.setEmailVerified(true);
        userRepository.save(user);
        return tokenFactory.create(user);
    }

    @Transactional
    public MessageResponse resendSignupOtp(EmailRequest req) {
        String email = normalize(req.email());
        userRepository.findByEmail(email)
                .filter(u -> !u.isEmailVerified() && u.getStatus() != UserStatus.BLOCKED)
                .ifPresent(u -> {
                    if (!otpService.isOnCooldown(email, OtpPurpose.SIGNUP)) {
                        otpService.sendOtp(email, OtpPurpose.SIGNUP);
                    }
                });
        return new MessageResponse(OTP_IF_EXISTS);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse login(LoginRequest req) {
        String email = normalize(req.email());
        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            passwordEncoder.matches(req.password(), dummyHash());
            audit.recordAuth("LOGIN_FAILED", email, null, false, "unknown email");
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            audit.recordAuth("LOGIN_REJECTED_LOCKED", email, user.getId(), false, "account is locked");
            throw new ApiException(ErrorCode.ACCOUNT_LOCKED);
        }
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            boolean nowLocked = registerFailedAttempt(user);
            audit.recordAuth(nowLocked ? "ACCOUNT_LOCKED" : "LOGIN_FAILED", email, user.getId(), false,
                    nowLocked ? "locked after " + MAX_FAILED_ATTEMPTS + " failed attempts" : "wrong password");
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS);
        }
        if (user.getStatus() == UserStatus.BLOCKED) {
            audit.recordAuth("LOGIN_REJECTED_BLOCKED", email, user.getId(), false, "blocked account");
            throw new ApiException(ErrorCode.ACCOUNT_BLOCKED);
        }
        if (!user.isEmailVerified()) {
            throw new ApiException(ErrorCode.EMAIL_NOT_VERIFIED);
        }

        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);
        audit.recordAuth("LOGIN_SUCCESS", email, user.getId(), true, null);
        return tokenFactory.create(user);
    }
    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse refresh(RefreshRequest req) {
        RefreshTokenService.Rotated rotated = refreshTokenService.rotate(req.refreshToken());
        User user = rotated.user();
        if (user.getStatus() == UserStatus.BLOCKED) {
            refreshTokenService.revokeAll(user.getId());
            throw new ApiException(ErrorCode.ACCOUNT_BLOCKED);
        }
        return tokenFactory.build(user, rotated.refreshToken());
    }

   @Transactional
    public MessageResponse forgotPassword(EmailRequest req) {
        String email = normalize(req.email());
        userRepository.findByEmail(email)
                .filter(u -> u.getStatus() != UserStatus.BLOCKED)
                .ifPresent(u -> {
                    if (!otpService.isOnCooldown(email, OtpPurpose.RESET_PASSWORD)) {
                        otpService.sendOtp(email, OtpPurpose.RESET_PASSWORD);
                    }
                });
        return new MessageResponse(OTP_IF_EXISTS);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public MessageResponse resetPassword(ResetPasswordRequest req) {
        String email = normalize(req.email());
        otpService.verifyOtp(email, OtpPurpose.RESET_PASSWORD, req.otp());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(ErrorCode.OTP_INVALID));
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setEmailVerified(true);
        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);
        refreshTokenService.revokeAll(user.getId());
        return new MessageResponse("تم تغيير كلمة السر بنجاح");
    }

    private boolean registerFailedAttempt(User user) {
        int attempts = user.getFailedAttempts() + 1;
        user.setFailedAttempts(attempts);
        boolean locked = attempts >= MAX_FAILED_ATTEMPTS;
        if (locked) {
            user.setLockedUntil(Instant.now().plus(LOCK_DURATION));
            user.setFailedAttempts(0);
        }
        userRepository.save(user);
        return locked;
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
