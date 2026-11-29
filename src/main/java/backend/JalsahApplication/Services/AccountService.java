package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Request.ChangePasswordRequest;
import backend.JalsahApplication.Dto.Request.CreateAdminRequest;
import backend.JalsahApplication.Dto.Request.DeviceTokenRequest;
import backend.JalsahApplication.Dto.Response.AuthResponse;
import backend.JalsahApplication.Dto.Response.MeResponse;
import backend.JalsahApplication.Dto.Response.MessageResponse;
import backend.JalsahApplication.Entity.Admin;
import backend.JalsahApplication.Entity.User;
import backend.JalsahApplication.Reposotiry.AdminRepository;
import backend.JalsahApplication.Reposotiry.DoctorInfoRepository;
import backend.JalsahApplication.Reposotiry.UserRepository;
import backend.JalsahApplication.comon.Enum.Role;
import backend.JalsahApplication.comon.Enum.UserStatus;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final UserRepository userRepository;
    private final DoctorInfoRepository doctorInfoRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final AuthTokenFactory tokenFactory;

    @Transactional(readOnly = true)
    public MeResponse me(String userId) {
        User u = getUser(userId);
        return new MeResponse(u.getId(), u.getEmail(), u.getRole().name(), u.getStatus().name(), u.isEmailVerified());
    }

    @Transactional
    public AuthResponse changePassword(String userId, ChangePasswordRequest req) {
        User user = getUser(userId);
        if (!passwordEncoder.matches(req.oldPassword(), user.getPasswordHash())) {
            throw new ApiException(ErrorCode.WRONG_PASSWORD);
        }
        if (passwordEncoder.matches(req.newPassword(), user.getPasswordHash())) {
            throw new ApiException(ErrorCode.SAME_PASSWORD);
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
        refreshTokenService.revokeAll(userId);
        return tokenFactory.create(user);
    }

    @Transactional
    public MessageResponse updateDeviceToken(String userId, DeviceTokenRequest req) {
        User user = getUser(userId);
        user.setDeviceToken(req.deviceToken());
        userRepository.save(user);
        doctorInfoRepository.findByUserId(userId).ifPresent(d -> {
            d.setDeviceToken(req.deviceToken());
            doctorInfoRepository.save(d);
        });
        return new MessageResponse("تم تحديث الجهاز");
    }

    @Transactional
    public void logout(String userId) {
        User user = getUser(userId);
        user.setDeviceToken(null);
        userRepository.save(user);
        doctorInfoRepository.findByUserId(userId).ifPresent(d -> {
            d.setDeviceToken(null);
            doctorInfoRepository.save(d);
        });
        refreshTokenService.revokeAll(userId);
    }

    @Transactional
    public MessageResponse createAdmin(CreateAdminRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }
        User user = userRepository.save(User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .emailVerified(true)
                .build());
        adminRepository.save(Admin.builder()
                .user(user)
                .email(email)
                .username(req.username().trim())
                .build());
        return new MessageResponse("تم إنشاء حساب الأدمن");
    }

    private User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
    }
}