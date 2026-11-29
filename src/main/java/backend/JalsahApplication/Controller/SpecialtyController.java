package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Response.SpecialtyResponse;
import backend.JalsahApplication.Services.SpecialtyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/specialties")
@RequiredArgsConstructor
@Tag(name = "Specialties")
public class SpecialtyController {

    private final SpecialtyService service;

    @GetMapping
    public List<SpecialtyResponse> list() {
        return service.findAll();
    }
}
