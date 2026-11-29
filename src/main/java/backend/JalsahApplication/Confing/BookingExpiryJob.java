package backend.JalsahApplication.Confing;


import backend.JalsahApplication.Services.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingExpiryJob {

    private final BookingService bookingService;

    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void releaseExpiredLocks() {
        List<BookingService.StaleSelection> stale = bookingService.findStale();
        for (BookingService.StaleSelection s : stale) {
            try {
                bookingService.expireOne(s.postId(), s.doctorId());   // each in its own transaction
            } catch (Exception e) {
                log.warn("Failed to expire lock for post {}: {}", s.postId(), e.getMessage());
            }
        }
        if (!stale.isEmpty()) {
            log.info("Booking expiry: processed {} stale lock(s)", stale.size());
        }
    }
}