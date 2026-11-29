package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Request.PostRequest;
import backend.JalsahApplication.Dto.Request.StatisticsRequest;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Dto.Response.PostResponse;
import backend.JalsahApplication.Entity.Post;
import backend.JalsahApplication.Entity.User;
import backend.JalsahApplication.Mapping.PostMapper;
import backend.JalsahApplication.Reposotiry.DoctorCaseSelectionRepository;
import backend.JalsahApplication.Reposotiry.PostRepository;
import backend.JalsahApplication.Reposotiry.UserRepository;
import backend.JalsahApplication.comon.Enum.Role;
import backend.JalsahApplication.comon.Enum.SelectionStatus;
import backend.JalsahApplication.comon.Enum.UserStatus;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PostService {

    private static final int MAX_PAGE_SIZE = 50;

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostMapper mapper;
    private final DoctorCaseSelectionRepository selectionRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public PageResponse<PostResponse> list(String userId, int page, int size) {
        User viewer = activeUser(userId);
        boolean admin = viewer.getRole() == Role.ADMIN;
        return PageResponse.from(
                postRepository.findAll(pageable(page, size)).map(p -> mapper.toResponse(p, userId, admin)));
    }

    @Transactional(readOnly = true)
    public PostResponse get(String userId, String postId) {
        User viewer = activeUser(userId);
        return mapper.toResponse(find(postId), userId, viewer.getRole() == Role.ADMIN);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostResponse> listMine(String adminId, int page, int size) {
        return PageResponse.from(
                postRepository.findAllByCreatedBy(adminId, pageable(page, size))
                        .map(p -> mapper.toResponse(p, adminId, true)));
    }

    @Transactional
    public PostResponse create(String adminId, PostRequest req) {
        Post post = mapper.toEntity(req);
        post.setCreatedBy(adminId);
        Post saved = postRepository.save(post);
        notificationService.broadcastToDoctors("حالة جديدة", "تمت إضافة حالة جديدة: " + saved.getStatistics(),
                Map.of("type", "new_post", "post_id", saved.getId()));
        return mapper.toResponse(saved, adminId, true);
    }

    @Transactional
    public PostResponse update(String adminId, String postId, PostRequest req) {
        Post post = find(postId);
        mapper.apply(post, req);
        return mapper.toResponse(postRepository.save(post), adminId, true);
    }

    @Transactional
    public PostResponse updateStatistics(String adminId, String postId, StatisticsRequest req) {
        Post post = find(postId);
        post.setStatistics(req.statistics().trim());
        return mapper.toResponse(postRepository.save(post), adminId, true);
    }

    @Transactional
    public void delete(String postId) {
        Post post = postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        if (post.isBooked()) {
            throw new ApiException(ErrorCode.POST_ALREADY_BOOKED);
        }
        if (selectionRepository.existsByPostIdAndStatus(postId, SelectionStatus.PENDING_REVIEW)) {
            throw new ApiException(ErrorCode.BOOKING_UNDER_REVIEW, "لا يمكن حذف حالة قيد مراجعة الدفع");
        }
        selectionRepository.deleteByPostId(postId);
        postRepository.delete(post);
    }

    private Post find(String postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
    }

    private User activeUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new ApiException(ErrorCode.ACCOUNT_BLOCKED);
        }
        if (user.getStatus() == UserStatus.PENDING) {
            throw new ApiException(ErrorCode.ACCOUNT_PENDING);
        }
        return user;
    }

    private Pageable pageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize,
                Sort.by(Sort.Order.asc("booked"), Sort.Order.desc("createdAt")));
    }
}
