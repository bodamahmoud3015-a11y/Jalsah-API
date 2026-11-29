package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Request.CreateAdminRequest;
import backend.JalsahApplication.Dto.Response.MessageResponse;
import backend.JalsahApplication.Services.AccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/admins")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Accounts")
public class AdminAccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<MessageResponse> create(@Valid @RequestBody CreateAdminRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAdmin(request));
    }
}
