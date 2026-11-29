package backend.JalsahApplication.Services;



import backend.JalsahApplication.Dto.Response.AuthResponse;
import backend.JalsahApplication.Entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthTokenFactory {

    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;


    public AuthResponse create(User user) {
        return build(user, refreshTokenService.issue(user));
    }

    public AuthResponse build(User user, String refreshToken) {
        return new AuthResponse(
                jwtService.generateAccessToken(user),
                refreshToken,
                "Bearer",
                jwtService.getAccessTtlSeconds(),
                user.getId(),
                user.getRole().name(),
                user.getStatus().name()
        );
    }
}