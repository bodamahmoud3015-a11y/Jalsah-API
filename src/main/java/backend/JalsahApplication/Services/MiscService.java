package backend.JalsahApplication.Services;


import backend.JalsahApplication.Dto.Request.DiseaseRequest;
import backend.JalsahApplication.Dto.Request.SocialLinkRequest;
import backend.JalsahApplication.Dto.Response.DiseaseResponse;
import backend.JalsahApplication.Dto.Response.SocialLinkResponse;
import backend.JalsahApplication.Entity.Disease;
import backend.JalsahApplication.Entity.SocialMediaLink;
import backend.JalsahApplication.Reposotiry.DiseaseRepository;
import backend.JalsahApplication.Reposotiry.SocialMediaLinkRepository;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MiscService {

    private final SocialMediaLinkRepository linkRepository;
    private final DiseaseRepository diseaseRepository;

    @Transactional(readOnly = true)
    public List<SocialLinkResponse> links() {
        return linkRepository.findAllByOrderByPlatformNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public SocialLinkResponse upsertLink(SocialLinkRequest req) {
        String platform = req.platformName().trim();
        SocialMediaLink link = linkRepository.findByPlatformNameIgnoreCase(platform)
                .orElseGet(() -> SocialMediaLink.builder().platformName(platform).build());
        link.setUrl(req.url().trim());
        return toResponse(linkRepository.save(link));
    }

    @Transactional
    public void deleteLink(String id) {
        SocialMediaLink link = linkRepository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        linkRepository.delete(link);
    }

    @Transactional(readOnly = true)
    public List<DiseaseResponse> diseases(String query) {
        List<Disease> list = (query == null || query.isBlank())
                ? diseaseRepository.findAllByOrderByNameAsc()
                : diseaseRepository.findAllByNameContainingIgnoreCaseOrderByNameAsc(query.trim());
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional
    public DiseaseResponse createDisease(DiseaseRequest req) {
        String name = req.name().trim();
        if (diseaseRepository.existsByNameIgnoreCase(name)) {
            throw new ApiException(ErrorCode.DISEASE_ALREADY_EXISTS);
        }
        return toResponse(diseaseRepository.save(Disease.builder()
                .name(name).description(blankToNull(req.description())).build()));
    }

    @Transactional
    public DiseaseResponse updateDisease(Long id, DiseaseRequest req) {
        Disease disease = diseaseRepository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        String name = req.name().trim();
        if (diseaseRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new ApiException(ErrorCode.DISEASE_ALREADY_EXISTS);
        }
        disease.setName(name);
        disease.setDescription(blankToNull(req.description()));
        return toResponse(diseaseRepository.save(disease));
    }

    @Transactional
    public void deleteDisease(Long id) {
        Disease disease = diseaseRepository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND));
        diseaseRepository.delete(disease);
    }

    private SocialLinkResponse toResponse(SocialMediaLink l) {
        return new SocialLinkResponse(l.getId(), l.getPlatformName(), l.getUrl(), l.getCreatedAt(), l.getUpdatedAt());
    }

    private DiseaseResponse toResponse(Disease d) {
        return new DiseaseResponse(d.getId(), d.getName(), d.getDescription(), d.getCreatedAt(), d.getUpdatedAt());
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
