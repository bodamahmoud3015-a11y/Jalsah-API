package backend.JalsahApplication.Controller;

import backend.JalsahApplication.Dto.Request.ChangePasswordRequest;
import backend.JalsahApplication.Dto.Request.DeviceTokenRequest;
import backend.JalsahApplication.Dto.Response.AuthResponse;
import backend.JalsahApplication.Dto.Response.MeResponse;
import backend.JalsahApplication.Dto.Response.MessageResponse;
import backend.JalsahApplication.Services.AccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
@Tag(name = "Account")
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/me")
    public MeResponse me(Authentication auth) {
        return accountService.me(auth.getName());
    }

    @PostMapping("/change-password")
    public AuthResponse changePassword(Authentication auth, @Valid @RequestBody ChangePasswordRequest request) {
        return accountService.changePassword(auth.getName(), request);
    }

    @PutMapping("/device-token")
    public MessageResponse deviceToken(Authentication auth, @Valid @RequestBody DeviceTokenRequest request) {
        return accountService.updateDeviceToken(auth.getName(), request);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Authentication auth) {
        accountService.logout(auth.getName());
        return ResponseEntity.noContent().build();
    }
}
