package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Response.ProfileResponse;
import backend.JalsahApplication.Services.ProfileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/account/profile")
@RequiredArgsConstructor
@Tag(name = "Account")
public class ProfileController {

    private final ProfileService service;

    @GetMapping
    public ProfileResponse get(Authentication auth) {
        return service.get(auth.getName());
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProfileResponse update(Authentication auth,
                                  @RequestParam("name") String name,
                                  @RequestPart(value = "image", required = false) MultipartFile image) {
        return service.update(auth.getName(), name, image);
    }
}
