package backend.JalsahApplication.Confing;


import backend.JalsahApplication.Dto.Request.CreateAdminRequest;
import backend.JalsahApplication.Reposotiry.UserRepository;
import backend.JalsahApplication.Services.AccountService;
import backend.JalsahApplication.comon.Enum.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private final UserRepository userRepository;
    private final AccountService accountService;

    @Value("${app.bootstrap.admin-email:}")
    private String email;

    @Value("${app.bootstrap.admin-password:}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        if (password.length() < 8) {
            log.error("BOOTSTRAP_ADMIN_PASSWORD must be at least 8 characters. Admin not created.");
            return;
        }
        accountService.createAdmin(new CreateAdminRequest("Admin", email, password));
        log.warn("First admin created: {} - remove BOOTSTRAP_ADMIN_* from .env now.", email);
    }
}