package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Response.ProfileResponse;
import backend.JalsahApplication.Entity.Admin;
import backend.JalsahApplication.Entity.DoctorInfo;
import backend.JalsahApplication.Entity.User;
import backend.JalsahApplication.Reposotiry.AdminRepository;
import backend.JalsahApplication.Reposotiry.DoctorInfoRepository;
import backend.JalsahApplication.Reposotiry.UserRepository;
import backend.JalsahApplication.comon.Enum.FileKind;
import backend.JalsahApplication.comon.Enum.Role;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final DoctorInfoRepository doctorInfoRepository;
    private final AdminRepository adminRepository;
    private final FileStorageService storage;

    @Transactional(readOnly = true)
    public ProfileResponse get(String userId) {
        User user = findUser(userId);
        if (user.getRole() == Role.ADMIN) {
            Admin admin = adminRepository.findByUserId(userId).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
            return new ProfileResponse(userId, user.getEmail(), "ADMIN", admin.getUsername(),
                    storage.url(FileKind.PROFILE, admin.getImageUrl()));
        }
        DoctorInfo doctor = doctorInfoRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        return new ProfileResponse(userId, user.getEmail(), "DOCTOR", doctor.getFullName(),
                storage.url(FileKind.PROFILE, doctor.getImage()));
    }

    @Transactional
    public ProfileResponse update(String userId, String name, MultipartFile image) {
        String clean = name == null ? "" : name.trim();
        if (clean.length() < 3 || clean.length() > 100) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "الاسم يجب أن يكون بين 3 و100 حرف");
        }
        User user = findUser(userId);
        boolean hasImage = image != null && !image.isEmpty();

        if (user.getRole() == Role.ADMIN) {
            Admin admin = adminRepository.findByUserId(userId).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
            admin.setUsername(clean);
            if (hasImage) {
                String old = admin.getImageUrl();
                admin.setImageUrl(storage.save(FileKind.PROFILE, image));
                storage.deleteQuietly(FileKind.PROFILE, old);
            }
            adminRepository.save(admin);
        } else {
            DoctorInfo doctor = doctorInfoRepository.findByUserId(userId)
                    .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
            doctor.setFullName(clean);
            if (hasImage) {
                String old = doctor.getImage();
                doctor.setImage(storage.save(FileKind.PROFILE, image));
                storage.deleteQuietly(FileKind.PROFILE, old);
            }
            doctorInfoRepository.save(doctor);
        }
        return get(userId);
    }

    private User findUser(String userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
    }
}
