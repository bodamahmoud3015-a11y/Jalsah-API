package backend.JalsahApplication.Mapping;


import backend.JalsahApplication.Dto.Response.DoctorSummaryResponse;
import backend.JalsahApplication.Dto.Response.PaymentResponse;
import backend.JalsahApplication.Dto.Response.PostResponse;
import backend.JalsahApplication.Entity.DoctorInfo;
import backend.JalsahApplication.Entity.Payment;
import backend.JalsahApplication.Services.FileStorageService;
import backend.JalsahApplication.comon.Enum.FileKind;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentMapper {

    private final FileStorageService storage;

    public PaymentResponse toResponse(Payment p, PostResponse post, DoctorSummaryResponse doctor) {
        return new PaymentResponse(
                p.getId(),
                p.getDoctorId(),
                p.getPostId(),
                p.getMethod(),
                p.getSenderInfo(),
                p.getAmount().stripTrailingZeros().toPlainString(),
                storage.url(FileKind.PAYMENT, p.getScreenshotFile()),
                p.getTransferDatetime(),
                p.getStatus().json(),
                p.isPaymentVerified(),
                p.getRejectionReason(),
                p.getCreatedAt(),
                post,
                doctor
        );
    }

    public DoctorSummaryResponse toDoctorSummary(DoctorInfo d) {
        return new DoctorSummaryResponse(
                d.getId(),
                d.getUser().getId(),
                d.getFullName(),
                d.getEmail(),
                d.getPhone(),
                storage.url(FileKind.PROFILE, d.getImage()),
                d.getGender()
        );
    }
}