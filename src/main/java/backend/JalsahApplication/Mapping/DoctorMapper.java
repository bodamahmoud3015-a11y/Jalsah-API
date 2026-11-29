package backend.JalsahApplication.Mapping;


import backend.JalsahApplication.Dto.Response.DoctorResponse;
import backend.JalsahApplication.Entity.DoctorInfo;
import backend.JalsahApplication.Services.FileStorageService;
import backend.JalsahApplication.comon.Enum.FileKind;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class DoctorMapper {

    private final FileStorageService storage;

    public DoctorResponse toResponse(DoctorInfo d) {
        return new DoctorResponse(
                d.getId(),
                d.getUser().getId(),
                d.getFullName(),
                storage.url(FileKind.PROFILE, d.getImage()),
                d.getPhone(),
                d.getEmail(),
                d.getGender(),
                d.getAge(),
                d.getAddress(),
                d.getActive(),
                d.getCreatedAt(),
                new ArrayList<>(d.getSpecialty())
        );
    }
}
