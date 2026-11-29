package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Request.RefundReasonRequest;
import backend.JalsahApplication.Dto.Request.RefundReasonResponse;
import backend.JalsahApplication.Dto.Request.RejectRefundRequest;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Dto.Response.RefundResponse;
import backend.JalsahApplication.Services.RefundReasonService;
import backend.JalsahApplication.Services.RefundService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Refunds")
public class AdminRefundController {

    private final RefundService refundService;
    private final RefundReasonService reasonService;

    @GetMapping("/refunds")
    public PageResponse<RefundResponse> list(Authentication auth,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size,
                                             @RequestParam(required = false) String status,
                                             @RequestParam(required = false, name = "q") String query) {
        return refundService.adminList(auth.getName(), page, size, status, query);
    }

    @PostMapping(value = "/refunds/{id}/approve", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RefundResponse approve(Authentication auth, @PathVariable String id,
                                  @RequestParam(value = "notes", required = false) String notes,
                                  @RequestPart("screenshot") MultipartFile screenshot) {
        return refundService.approve(auth.getName(), id, notes, screenshot);
    }

    @PatchMapping("/refunds/{id}/reject")
    public RefundResponse reject(Authentication auth, @PathVariable String id,
                                 @Valid @RequestBody(required = false) RejectRefundRequest request) {
        return refundService.reject(auth.getName(), id, request == null ? null : request.adminNotes());
    }

    @PostMapping("/refund-reasons")
    public ResponseEntity<RefundReasonResponse> createReason(@Valid @RequestBody RefundReasonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reasonService.create(request.reasonText()));
    }

    @PutMapping("/refund-reasons/{id}")
    public RefundReasonResponse updateReason(@PathVariable String id, @Valid @RequestBody RefundReasonRequest request) {
        return reasonService.update(id, request.reasonText());
    }

    @DeleteMapping("/refund-reasons/{id}")
    public ResponseEntity<Void> deleteReason(@PathVariable String id) {
        reasonService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
