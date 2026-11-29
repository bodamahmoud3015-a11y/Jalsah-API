package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Response.BookingResponse;
import backend.JalsahApplication.Services.BookingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
@Tag(name = "Booking")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/posts/{postId}/lock")
    public BookingResponse lock(Authentication auth, @PathVariable String postId) {
        return bookingService.lockCase(auth.getName(), postId);
    }

    @PostMapping("/posts/{postId}/unlock")
    public ResponseEntity<Void> unlock(Authentication auth, @PathVariable String postId) {
        bookingService.unlockCase(auth.getName(), postId);
        return ResponseEntity.noContent().build();
    }

    /** 200 with the active booking, or 204 when the doctor has none. */
    @GetMapping("/bookings/active")
    public ResponseEntity<BookingResponse> active(Authentication auth) {
        return bookingService.getActive(auth.getName())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}