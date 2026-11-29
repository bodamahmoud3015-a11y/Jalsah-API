package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Response.NotificationResponse;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Entity.AppNotification;
import backend.JalsahApplication.Entity.User;
import backend.JalsahApplication.Reposotiry.AppNotificationRepository;
import backend.JalsahApplication.Reposotiry.UserRepository;
import backend.JalsahApplication.comon.Enum.Role;
import backend.JalsahApplication.comon.Enum.UserStatus;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final AppNotificationRepository repository;
    private final UserRepository userRepository;
    private final FcmService fcm;


    @Transactional
    public void notifyUser(String userId, String title, String body, String type, Map<String, String> extra) {
        repository.save(AppNotification.builder()
                .userId(userId).title(title).body(body).type(type)
                .sentAt(Instant.now())
                .extraData(extra == null ? new HashMap<>() : new HashMap<>(extra))
                .build());
        userRepository.findById(userId).map(User::getDeviceToken)
                .ifPresent(token -> pushAsync(Set.of(token), title, body, type, extra));
    }

    @Transactional
    public void notifyAdmins(String title, String body, String type, Map<String, String> extra) {
        for (User admin : userRepository.findAllByRoleAndStatus(Role.ADMIN, UserStatus.ACTIVE)) {
            notifyUser(admin.getId(), title, body, type, extra);
        }
    }

    @Transactional(readOnly = true)
    public void broadcastToDoctors(String title, String body, Map<String, String> data) {
        Set<String> tokens = new HashSet<>();
        for (User doctor : userRepository.findAllByRoleAndStatus(Role.DOCTOR, UserStatus.ACTIVE)) {
            if (doctor.getDeviceToken() != null && !doctor.getDeviceToken().isBlank()) {
                tokens.add(doctor.getDeviceToken());
            }
        }
        pushAsync(tokens, title, body, data == null ? "general" : data.getOrDefault("type", "general"), data);
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(String userId, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Order.desc("sentAt")));
        return PageResponse.from(repository.findAllByUserId(userId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public long unreadCount(String userId) {
        return repository.countByUserIdAndSeenFalse(userId);
    }

    @Transactional
    public void markRead(String userId, String notificationId) {
        AppNotification n = repository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        n.setSeen(true);
    }

    @Transactional
    public void markAllRead(String userId) {
        repository.markAllSeen(userId);
    }

    private void pushAsync(Set<String> tokens, String title, String body, String type, Map<String, String> extra) {
        Map<String, String> data = new HashMap<>();
        if (extra != null) {
            extra.forEach((k, v) -> {
                if (k != null && v != null) data.put(k, v);
            });
        }
        data.put("type", type);
        tokens.stream().filter(Objects::nonNull)
                .forEach(t -> CompletableFuture.runAsync(() -> fcm.send(t, title, body, data)));
    }

    private NotificationResponse toResponse(AppNotification n) {
        return new NotificationResponse(n.getId(), n.getUserId(), n.getTitle(), n.getBody(), n.getType(),
                n.isSeen(), n.isCritical(), n.getSentAt(), new HashMap<>(n.getExtraData()));
    }
}
