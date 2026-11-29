package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Request.RejectPaymentRequest;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Dto.Response.PaymentResponse;
import backend.JalsahApplication.Services.PaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/payments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Payments")
public class AdminPaymentController {

    private final PaymentService paymentService;

    @GetMapping
    public PageResponse<PaymentResponse> list(Authentication auth,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "20") int size,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(required = false, name = "q") String query) {
        return paymentService.adminList(auth.getName(), page, size, status, query);
    }

    @PatchMapping("/{id}/approve")
    public PaymentResponse approve(Authentication auth, @PathVariable String id) {
        return paymentService.approve(auth.getName(), id);
    }

    @PatchMapping("/{id}/reject")
    public PaymentResponse reject(Authentication auth, @PathVariable String id,
                                  @Valid @RequestBody(required = false) RejectPaymentRequest request) {
        return paymentService.reject(auth.getName(), id, request == null ? null : request.rejectionReason());
    }
}
