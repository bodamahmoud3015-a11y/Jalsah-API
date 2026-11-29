package backend.JalsahApplication.Services;


import backend.JalsahApplication.comon.Enum.OtpPurpose;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MailService {

    private final JavaMailSender sender;
    private final String from;
    private final boolean devLogOtp;

    public MailService(JavaMailSender sender,
                       @Value("${app.mail.from:}") String from,
                       @Value("${app.mail.dev-log-otp:false}") boolean devLogOtp) {
        this.sender = sender;
        this.from = from;
        this.devLogOtp = devLogOtp;
    }

    public void sendOtp(String to, String code, OtpPurpose purpose) {
        if (devLogOtp) {
            log.warn("[DEV MODE] OTP for {} ({}): {}", to, purpose, code);
            return;
        }
        if (from == null || from.isBlank()) {
            log.error("SMTP is not configured (SMTP_FROM is empty)");
            throw new ApiException(ErrorCode.EMAIL_SEND_FAILED);
        }

        String subject = purpose == OtpPurpose.RESET_PASSWORD
                ? "Jalsah - رمز استعادة كلمة السر"
                : "Jalsah - رمز تأكيد البريد الإلكتروني";
        String text = "رمز التحقق الخاص بك هو: " + code
                + "\nصالح لمدة 10 دقائق.\nلا تشارك هذا الرمز مع أي شخص.";

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            sender.send(message);
        } catch (MailException e) {
            log.error("Failed to send OTP email", e);
            throw new ApiException(ErrorCode.EMAIL_SEND_FAILED);
        }
    }
}