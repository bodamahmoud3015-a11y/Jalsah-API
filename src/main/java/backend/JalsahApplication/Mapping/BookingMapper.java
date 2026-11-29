package backend.JalsahApplication.Mapping;


import backend.JalsahApplication.Dto.Response.BookingResponse;
import backend.JalsahApplication.Entity.DoctorCaseSelection;
import backend.JalsahApplication.Entity.Post;
import backend.JalsahApplication.comon.Enum.SelectionStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

@Component
public class BookingMapper {

    private final PostMapper postMapper;
    private final long lockMinutes;

    public BookingMapper(PostMapper postMapper,
                         @Value("${app.booking.lock-minutes:5}") long lockMinutes) {
        this.postMapper = postMapper;
        this.lockMinutes = lockMinutes;
    }

    public BookingResponse toResponse(DoctorCaseSelection s, Post post, String viewerId) {
        Instant startedAt = s.getLockedAt() != null ? s.getLockedAt() : s.getCreatedAt();
        Instant expiresAt = (s.getStatus() == SelectionStatus.PENDING_PAYMENT && s.getLockedAt() != null)
                ? s.getLockedAt().plus(Duration.ofMinutes(lockMinutes))
                : null;

        return new BookingResponse(
                s.getId(),
                s.getPostId(),
                s.getDoctorId(),
                s.isBooked(),
                plain(s.getPrice()),
                s.getStatus().json(),
                startedAt,
                expiresAt,
                postMapper.toResponse(post, viewerId, false)
        );
    }

    private static String plain(BigDecimal v) {
        return v == null ? null : v.stripTrailingZeros().toPlainString();
    }
}