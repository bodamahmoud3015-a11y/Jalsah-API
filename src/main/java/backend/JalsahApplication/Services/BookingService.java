package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Response.BookingResponse;
import backend.JalsahApplication.Entity.DoctorCaseSelection;
import backend.JalsahApplication.Entity.DoctorInfo;
import backend.JalsahApplication.Entity.Post;
import backend.JalsahApplication.Entity.User;
import backend.JalsahApplication.Mapping.BookingMapper;
import backend.JalsahApplication.Reposotiry.DoctorCaseSelectionRepository;
import backend.JalsahApplication.Reposotiry.DoctorInfoRepository;
import backend.JalsahApplication.Reposotiry.PostRepository;
import backend.JalsahApplication.Reposotiry.UserRepository;
import backend.JalsahApplication.comon.Enum.Role;
import backend.JalsahApplication.comon.Enum.SelectionStatus;
import backend.JalsahApplication.comon.Enum.UserStatus;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import backend.JalsahApplication.comon.util.GenderUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {

    public record StaleSelection(String postId, String doctorId) {
    }

    private final PostRepository postRepository;
    private final DoctorCaseSelectionRepository selectionRepository;
    private final UserRepository userRepository;
    private final DoctorInfoRepository doctorInfoRepository;
    private final BookingMapper bookingMapper;

    @Value("${app.booking.lock-minutes:5}")
    private long lockMinutes;

    @Value("${app.booking.max-attempts:2}")
    private int maxAttempts;


    @Transactional
    public BookingResponse lockCase(String userId, String postId) {
        activeDoctor(userId);
        Post post = lockPost(postId);          // row lock: nobody else can lock/approve this case meanwhile
        Instant now = Instant.now();

        if (post.isBooked()) {
            throw new ApiException(ErrorCode.POST_UNAVAILABLE);
        }

        // Already my active lock: return it as is (the timer is NOT extended)
        DoctorCaseSelection mine = selectionRepository.findByPostIdAndDoctorId(postId, userId).orElse(null);
        if (mine != null && isActive(mine, now)) {
            return bookingMapper.toResponse(mine, post, userId);
        }

        if (attemptsUsed(post, userId) >= maxAttempts) {
            throw new ApiException(ErrorCode.BOOKING_ATTEMPTS_EXCEEDED);
        }

        checkGender(userId, post);

        // Someone else holds the lock?
        String holder = post.getLockedBy();
        if (holder != null && !holder.equals(userId)) {
            if (isLockHeld(post, now)) {
                throw new ApiException(ErrorCode.POST_LOCKED_BY_OTHER);
            }
            // The previous holder's lock is expired: close it and count it as an attempt for him
            selectionRepository.findByPostIdAndDoctorId(postId, holder)
                    .filter(s -> s.getStatus() == SelectionStatus.PENDING_PAYMENT)
                    .ifPresent(s -> release(post, s, holder));
            post.setLockedBy(null);
            post.setLockedAt(null);
        }

        // One active booking per doctor
        boolean hasOtherActive = !selectionRepository.findActiveByDoctor(
                userId, postId, SelectionStatus.PENDING_REVIEW, SelectionStatus.PENDING_PAYMENT, threshold(now)).isEmpty();
        if (hasOtherActive) {
            throw new ApiException(ErrorCode.ACTIVE_BOOKING_EXISTS);
        }

        // Take the lock
        post.setLockedBy(userId);
        post.setLockedAt(now);
        postRepository.save(post);

        DoctorCaseSelection selection = (mine != null)
                ? mine
                : DoctorCaseSelection.builder().postId(postId).doctorId(userId).build();
        selection.setStatus(SelectionStatus.PENDING_PAYMENT);
        selection.setBooked(false);
        selection.setPrice(post.getPrice());
        selection.setLockedAt(now);
        selection = selectionRepository.save(selection);

        return bookingMapper.toResponse(selection, post, userId);
    }

    // ======================================================================
    // Cancel the lock (replaces unlock_post_atomic). Idempotent.
    // A cancelled lock always counts as one used attempt.
    // ======================================================================
    @Transactional
    public void unlockCase(String userId, String postId) {
        activeDoctor(userId);
        Post post = lockPost(postId);

        if (post.isBooked()) {
            throw new ApiException(ErrorCode.POST_UNAVAILABLE);
        }

        DoctorCaseSelection selection = selectionRepository.findByPostIdAndDoctorId(postId, userId).orElse(null);
        if (selection == null) {
            return;
        }
        if (selection.getStatus() == SelectionStatus.PENDING_REVIEW) {
            throw new ApiException(ErrorCode.BOOKING_UNDER_REVIEW);
        }
        if (selection.getStatus() != SelectionStatus.PENDING_PAYMENT) {
            return;   // already cancelled/expired (e.g. by the expiry job): nothing to do
        }
        release(post, selection, userId);
    }

    // ======================================================================
    // The doctor's current active booking, if any (check_doctor_active_booking)
    // ======================================================================
    @Transactional(readOnly = true)
    public Optional<BookingResponse> getActive(String userId) {
        activeDoctor(userId);
        return selectionRepository.findActiveByDoctor(
                        userId, "", SelectionStatus.PENDING_REVIEW, SelectionStatus.PENDING_PAYMENT, threshold(Instant.now()))
                .stream()
                .findFirst()
                .flatMap(s -> postRepository.findById(s.getPostId())
                        .map(p -> bookingMapper.toResponse(s, p, userId)));
    }

    // ======================================================================
    // Expiry (called by BookingExpiryJob, each call in its own transaction)
    // ======================================================================
    @Transactional(readOnly = true)
    public List<StaleSelection> findStale() {
        return selectionRepository
                .findTop100ByStatusAndLockedAtBefore(SelectionStatus.PENDING_PAYMENT, threshold(Instant.now()))
                .stream()
                .map(s -> new StaleSelection(s.getPostId(), s.getDoctorId()))
                .toList();
    }

    @Transactional
    public void expireOne(String postId, String doctorId) {
        Post post = postRepository.findByIdForUpdate(postId).orElse(null);
        if (post == null) {
            return;
        }
        // loaded AFTER the row lock, so it reflects any concurrent change
        DoctorCaseSelection selection = selectionRepository.findByPostIdAndDoctorId(postId, doctorId).orElse(null);
        if (selection == null || selection.getStatus() != SelectionStatus.PENDING_PAYMENT) {
            return;
        }
        if (isActive(selection, Instant.now())) {
            return;
        }
        release(post, selection, doctorId);
    }

    // ======================================================================
    // helpers
    // ======================================================================
    private void release(Post post, DoctorCaseSelection selection, String doctorId) {
        selection.setStatus(SelectionStatus.CANCELLED);
        selection.setBooked(false);
        if (doctorId.equals(post.getLockedBy())) {
            post.setLockedBy(null);
            post.setLockedAt(null);
        }
        post.getRejectedDoctors().add(doctorId);   // counts as a used attempt
    }

    private boolean isActive(DoctorCaseSelection s, Instant now) {
        if (s.getStatus() == SelectionStatus.PENDING_REVIEW) {
            return true;   // under review: no timer
        }
        return s.getStatus() == SelectionStatus.PENDING_PAYMENT
                && s.getLockedAt() != null
                && s.getLockedAt().plus(Duration.ofMinutes(lockMinutes)).isAfter(now);
    }

    private boolean isLockHeld(Post post, Instant now) {
        if (post.getLockedBy() == null || post.getLockedAt() == null) {
            return false;
        }
        if (post.getLockedAt().plus(Duration.ofMinutes(lockMinutes)).isAfter(now)) {
            return true;
        }
        return selectionRepository.findByPostIdAndDoctorId(post.getId(), post.getLockedBy())
                .map(s -> s.getStatus() == SelectionStatus.PENDING_REVIEW)
                .orElse(false);
    }

    private long attemptsUsed(Post post, String userId) {
        return post.getRejectedDoctors().stream().filter(userId::equals).count();
    }

    private void checkGender(String userId, Post post) {
        String required = post.getRequiredDoctorGender();
        if (required == null || required.isBlank()) {
            return;
        }
        String doctorGender = doctorInfoRepository.findByUserId(userId)
                .map(DoctorInfo::getGender)
                .orElse(null);
        if (GenderUtil.isMismatch(doctorGender, required)) {
            throw new ApiException(ErrorCode.GENDER_MISMATCH, "هذه الحالة تتطلب " + required.trim() + " فقط");
        }
    }

    private Instant threshold(Instant now) {
        return now.minus(Duration.ofMinutes(lockMinutes));
    }

    private Post lockPost(String postId) {
        return postRepository.findByIdForUpdate(postId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
    }

    private User activeDoctor(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED));
        if (user.getRole() != Role.DOCTOR) {
            throw new ApiException(ErrorCode.FORBIDDEN);
        }
        if (user.getStatus() == UserStatus.BLOCKED) {
            throw new ApiException(ErrorCode.ACCOUNT_BLOCKED);
        }
        if (user.getStatus() == UserStatus.PENDING) {
            throw new ApiException(ErrorCode.ACCOUNT_PENDING);
        }
        return user;
    }
}
