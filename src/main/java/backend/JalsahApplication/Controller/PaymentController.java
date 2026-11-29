package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Response.PaymentInfoResponse;
import backend.JalsahApplication.Dto.Response.PaymentResponse;
import backend.JalsahApplication.Services.PaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
@Tag(name = "Payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PaymentResponse> submit(Authentication auth,
                                                  @RequestParam("post_id") String postId,
                                                  @RequestParam("method") String method,
                                                  @RequestParam("sender_info") String senderInfo,
                                                  @RequestParam("amount") BigDecimal amount,
                                                  @RequestParam("transfer_datetime") String transferDatetime,
                                                  @RequestPart("screenshot") MultipartFile screenshot) {
        PaymentResponse response = paymentService.submit(
                auth.getName(), postId, method, senderInfo, amount, transferDatetime, screenshot);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/latest")
    public ResponseEntity<PaymentResponse> latest(Authentication auth, @RequestParam("post_id") String postId) {
        return paymentService.latest(auth.getName(), postId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/my-info")
    public PaymentInfoResponse myInfo(Authentication auth) {
        return paymentService.myInfo(auth.getName());
    }
}
