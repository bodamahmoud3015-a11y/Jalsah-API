package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Request.SpecialtyRequest;
import backend.JalsahApplication.Dto.Response.SpecialtyResponse;
import backend.JalsahApplication.Entity.Specialty;
import backend.JalsahApplication.Mapping.SpecialtyMapper;
import backend.JalsahApplication.Reposotiry.SpecialtyRepository;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SpecialtyService {

    private final SpecialtyRepository repository;
    private final SpecialtyMapper mapper;

    @Transactional(readOnly = true)
    public List<SpecialtyResponse> findAll() {
        return mapper.toResponseList(repository.findAllByOrderByNameAsc());
    }

    @Transactional
    public SpecialtyResponse create(SpecialtyRequest req) {
        String name = req.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new ApiException(ErrorCode.SPECIALTY_ALREADY_EXISTS);
        }
        Specialty saved = repository.save(Specialty.builder().name(name).build());
        return mapper.toResponse(saved);
    }

    @Transactional
    public SpecialtyResponse update(String id, SpecialtyRequest req) {
        Specialty specialty = find(id);
        String newName = req.name().trim();

        if (repository.existsByNameIgnoreCaseAndIdNot(newName, id)) {
            throw new ApiException(ErrorCode.SPECIALTY_ALREADY_EXISTS);
        }

        String oldName = specialty.getName();
        specialty.setName(newName);
        repository.save(specialty);

        if (!oldName.equals(newName)) {
            repository.renameInDoctors(oldName, newName);
        }
        return mapper.toResponse(specialty);
    }

    @Transactional
    public void delete(String id) {
        Specialty specialty = find(id);
        repository.removeFromDoctors(specialty.getName());
        repository.delete(specialty);
    }

    private Specialty find(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
    }
}