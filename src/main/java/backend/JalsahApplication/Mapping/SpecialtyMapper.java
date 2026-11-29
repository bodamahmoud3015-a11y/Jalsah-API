package backend.JalsahApplication.Mapping;


import backend.JalsahApplication.Dto.Response.SpecialtyResponse;
import backend.JalsahApplication.Entity.Specialty;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SpecialtyMapper {

    SpecialtyResponse toResponse(Specialty specialty);

    List<SpecialtyResponse> toResponseList(List<Specialty> specialties);
}
