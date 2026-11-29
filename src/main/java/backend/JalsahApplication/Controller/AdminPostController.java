package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Dto.Request.PostRequest;
import backend.JalsahApplication.Dto.Request.StatisticsRequest;
import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Dto.Response.PostResponse;
import backend.JalsahApplication.Services.PostService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/posts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Posts")
public class AdminPostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostResponse> create(Authentication auth, @Valid @RequestBody PostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(postService.create(auth.getName(), request));
    }

    @PutMapping("/{id}")
    public PostResponse update(Authentication auth, @PathVariable String id,
                               @Valid @RequestBody PostRequest request) {
        return postService.update(auth.getName(), id, request);
    }

    @PatchMapping("/{id}/statistics")
    public PostResponse updateStatistics(Authentication auth, @PathVariable String id,
                                         @Valid @RequestBody StatisticsRequest request) {
        return postService.updateStatistics(auth.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        postService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mine")
    public PageResponse<PostResponse> mine(Authentication auth,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        return postService.listMine(auth.getName(), page, size);
    }
}
