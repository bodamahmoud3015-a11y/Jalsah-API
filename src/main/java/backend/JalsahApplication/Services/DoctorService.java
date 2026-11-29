package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Response.DoctorResponse;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Entity.DoctorInfo;
import backend.JalsahApplication.Entity.Specialty;
import backend.JalsahApplication.Entity.User;
import backend.JalsahApplication.Mapping.DoctorMapper;
import backend.JalsahApplication.Reposotiry.DoctorInfoRepository;
import backend.JalsahApplication.Reposotiry.SpecialtyRepository;
import backend.JalsahApplication.Reposotiry.UserRepository;
import backend.JalsahApplication.comon.Enum.FileKind;
import backend.JalsahApplication.comon.Enum.Role;
import backend.JalsahApplication.comon.Enum.UserStatus;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private static final Set<String> STATUSES = Set.of("pending", "active", "rejected", "blocked");

    private final DoctorInfoRepository doctorInfoRepository;
    private final UserRepository userRepository;
    private final SpecialtyRepository specialtyRepository;
    private final RefreshTokenService refreshTokenService;
    private final NotificationService notificationService;
    private final FileStorageService storage;
    private final DoctorMapper mapper;

    @Transactional(readOnly = true)
    public DoctorResponse me(String userId) {
        return mapper.toResponse(findByUser(userId));
    }

    @Transactional
    public DoctorResponse updateMyProfile(String userId, String fullName, String phone, String gender,
                                          Integer age, String address, List<String> specialties,
                                          MultipartFile image) {
        DoctorInfo doctor = findByUser(userId);

        String name = fullName == null ? "" : fullName.trim();
        if (name.length() < 3 || name.length() > 100) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "الاسم يجب أن يكون بين 3 و100 حرف");
        }
        String cleanPhone = phone == null ? "" : phone.trim();
        if (!cleanPhone.matches("^\\+?[0-9\\s-]{8,20}$")) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "رقم الهاتف غير صحيح");
        }
        String cleanGender = gender == null ? "" : gender.trim();
        if (cleanGender.isEmpty() || cleanGender.length() > 20) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "الجنس مطلوب");
        }
        if (age == null || age < 18 || age > 100) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "العمر غير صحيح");
        }
        String cleanAddress = address == null ? "" : address.trim();
        if (cleanAddress.isEmpty() || cleanAddress.length() > 500) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "العنوان مطلوب");
        }

        boolean genderChanged = doctor.getGender() != null && !doctor.getGender().isBlank()
                && !doctor.getGender().equalsIgnoreCase(cleanGender);
        if ("active".equals(doctor.getActive()) && genderChanged) {
            throw new ApiException(ErrorCode.FORBIDDEN, "لا يمكن تغيير الجنس بعد تفعيل الحساب");
        }

        doctor.setFullName(name);
        doctor.setPhone(cleanPhone);
        doctor.setGender(cleanGender);
        doctor.setAge(age);
        doctor.setAddress(cleanAddress);
        doctor.setSpecialty(validSpecialties(specialties));

        if (image != null && !image.isEmpty()) {
            String oldImage = doctor.getImage();
            doctor.setImage(storage.save(FileKind.PROFILE, image));
            storage.deleteQuietly(FileKind.PROFILE, oldImage);
        }
        return mapper.toResponse(doctorInfoRepository.save(doctor));
    }

    @Transactional(readOnly = true)
    public PageResponse<DoctorResponse> adminList(int page, int size, String active, String query) {
        String status = active == null ? "" : active.trim().toLowerCase();
        if (!status.isEmpty() && !STATUSES.contains(status)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "حالة الدكتور غير صحيحة");
        }
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Order.desc("createdAt")));
        return PageResponse.from(doctorInfoRepository.search(status, likePattern(query), pageable)
                .map(mapper::toResponse));
    }

    @Transactional
    public DoctorResponse changeStatus(String doctorUserId, String active) {
        String value = active == null ? "" : active.trim().toLowerCase();
        if (!STATUSES.contains(value)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "حالة الدكتور غير صحيحة");
        }
        DoctorInfo doctor = findByUser(doctorUserId);
        User user = doctor.getUser();
        if (user.getRole() != Role.DOCTOR) {
            throw new ApiException(ErrorCode.NOT_FOUND);
        }

        if ("active".equals(value)) {
            if (!user.isEmailVerified()) {
                throw new ApiException(ErrorCode.EMAIL_NOT_VERIFIED, "لا يمكن تفعيل حساب لم يؤكد بريده الإلكتروني");
            }
            user.setStatus(UserStatus.ACTIVE);
        } else {
            user.setStatus("blocked".equals(value) ? UserStatus.BLOCKED : UserStatus.PENDING);
            refreshTokenService.revokeAll(user.getId());
            user.setDeviceToken(null);
            doctor.setDeviceToken(null);
        }
        doctor.setActive(value);
        userRepository.save(user);
        doctorInfoRepository.save(doctor);

        if ("active".equals(value)) {
            notificationService.notifyUser(user.getId(), "تم تفعيل حسابك",
                    "تم قبول حسابك، يمكنك الآن البدء في استقبال الحالات.", "account_status",
                    Map.of("status", "active"));
        } else if ("rejected".equals(value)) {
            notificationService.notifyUser(user.getId(), "تم رفض طلب التسجيل",
                    "عذراً، لم يتم قبول طلب تسجيلك. برجاء التواصل مع الإدارة.", "account_status",
                    Map.of("status", "rejected"));
        }
        return mapper.toResponse(doctor);
    }

    private DoctorInfo findByUser(String userId) {
        return doctorInfoRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
    }

    private List<String> validSpecialties(List<String> names) {
        Set<String> clean = new LinkedHashSet<>();
        if (names != null) {
            names.forEach(n -> {
                if (n != null && !n.isBlank()) clean.add(n.trim());
            });
        }
        if (clean.isEmpty() || clean.size() > 10) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "اختر من تخصص إلى 10 تخصصات");
        }
        List<String> found = specialtyRepository.findAllByNameIn(clean).stream().map(Specialty::getName).toList();
        if (found.size() != clean.size()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "أحد التخصصات غير موجود");
        }
        return found;
    }

    private String likePattern(String query) {
        if (query == null) return "%";
        String q = query.trim().toLowerCase().replace("%", "").replace("_", "").replace("\\", "");
        return q.isEmpty() ? "%" : "%" + q + "%";
    }
}
