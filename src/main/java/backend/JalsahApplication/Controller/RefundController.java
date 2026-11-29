package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Request.CreateRefundRequest;
import backend.JalsahApplication.Dto.Request.RefundReasonResponse;
import backend.JalsahApplication.Dto.Response.RefundStatusResponse;
import backend.JalsahApplication.Services.RefundReasonService;
import backend.JalsahApplication.Services.RefundService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Refunds")
public class RefundController {

    private final RefundService refundService;
    private final RefundReasonService reasonService;

    @PostMapping("/api/refunds")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<RefundStatusResponse> request(Authentication auth, @Valid @RequestBody CreateRefundRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(refundService.request(auth.getName(), request));
    }

    @GetMapping("/api/refunds/status")
    @PreAuthorize("hasRole('DOCTOR')")
    public RefundStatusResponse status(Authentication auth, @RequestParam("post_id") String postId) {
        return refundService.status(auth.getName(), postId);
    }

    @DeleteMapping("/api/refunds/post/{postId}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<Void> cancel(Authentication auth, @PathVariable String postId) {
        refundService.cancelPending(auth.getName(), postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/refund-reasons")
    public List<RefundReasonResponse> reasons() {
        return reasonService.list();
    }
}