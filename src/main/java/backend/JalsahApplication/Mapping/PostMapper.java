package backend.JalsahApplication.Mapping;

import backend.JalsahApplication.Dto.Request.PostRequest;
import backend.JalsahApplication.Dto.Response.PostResponse;
import backend.JalsahApplication.Entity.Post;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class PostMapper {

    private static final String OTHER = "other";

    public Post toEntity(PostRequest r) {
        Post post = new Post();
        apply(post, r);
        return post;
    }

    public void apply(Post p, PostRequest r) {
        p.setName(r.name().trim());
        p.setLocation(r.location().trim());
        p.setLinkLocation(blankToNull(r.linkLocation()));
        p.setPhone(r.phone().trim());
        p.setAnotherPhone(blankToNull(r.anotherPhone()));
        p.setPrice(r.price());
        p.setCommission(r.commission());
        p.setGender(blankToNull(r.gender()));
        p.setDescription(blankToNull(r.description()));
        p.setAge(r.age());
        p.setStatistics(r.statistics().trim());
        p.setRequiredDoctorGender(blankToNull(r.requiredDoctorGender()));
    }


    public PostResponse toResponse(Post p, String viewerId, boolean isAdmin) {
        boolean patientDataVisible = isAdmin || (p.isBooked() && viewerId.equals(p.getBookedBy()));

        return new PostResponse(
                p.getId(),
                patientDataVisible ? p.getName() : null,
                p.getLocation(),
                patientDataVisible ? p.getLinkLocation() : null,
                patientDataVisible ? p.getPhone() : null,
                patientDataVisible ? p.getAnotherPhone() : null,
                plain(p.getPrice()),
                p.getGender(),
                patientDataVisible ? p.getDescription() : null,
                p.getAge(),
                p.getStatistics(),
                p.getCreatedAt(),
                p.getBookDate(),
                plain(p.getCommission()),
                isAdmin ? p.getCreatedBy() : null,
                p.getRequiredDoctorGender(),
                p.isBooked(),
                isAdmin ? p.getBookedBy() : mask(p.getBookedBy(), viewerId),
                isAdmin ? p.getLockedBy() : mask(p.getLockedBy(), viewerId),
                p.getLockedAt(),
                isAdmin ? new ArrayList<>(p.getRejectedDoctors()) : mine(p.getRejectedDoctors(), viewerId)
        );
    }

    private static String mask(String userId, String viewerId) {
        if (userId == null) return null;
        return userId.equals(viewerId) ? userId : OTHER;
    }

    private static List<String> mine(List<String> ids, String viewerId) {
        return ids.stream().filter(viewerId::equals).toList();
    }

    private static String plain(BigDecimal v) {
        return v == null ? null : v.stripTrailingZeros().toPlainString();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}