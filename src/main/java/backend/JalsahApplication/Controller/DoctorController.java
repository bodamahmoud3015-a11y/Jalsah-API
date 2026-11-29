package backend.JalsahApplication.Controller;

import backend.JalsahApplication.Dto.Response.DoctorResponse;
import backend.JalsahApplication.Services.DoctorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/doctors/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
@Tag(name = "Doctor")
public class DoctorController {

    private final DoctorService service;

    @GetMapping
    public DoctorResponse me(Authentication auth) {
        return service.me(auth.getName());
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DoctorResponse update(Authentication auth,
                                 @RequestParam("full_name") String fullName,
                                 @RequestParam("phone") String phone,
                                 @RequestParam("gender") String gender,
                                 @RequestParam("age") Integer age,
                                 @RequestParam("address") String address,
                                 @RequestParam("specialty") List<String> specialty,
                                 @RequestPart(value = "image", required = false) MultipartFile image) {
        return service.updateMyProfile(auth.getName(), fullName, phone, gender, age, address, specialty, image);
    }
}