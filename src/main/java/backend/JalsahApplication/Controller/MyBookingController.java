package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Response.MyBookingResponse;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Services.BookingQueryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
@Tag(name = "Booking")
public class MyBookingController {

    private final BookingQueryService service;

    @GetMapping
    public PageResponse<MyBookingResponse> list(Authentication auth,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return service.list(auth.getName(), page, size);
    }

    @GetMapping("/by-post/{postId}")
    public ResponseEntity<MyBookingResponse> byPost(Authentication auth, @PathVariable String postId) {
        return service.byPost(auth.getName(), postId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
