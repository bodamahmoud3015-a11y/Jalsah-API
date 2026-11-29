package backend.JalsahApplication.Controller;



import backend.JalsahApplication.Dto.Response.PageResponse;
import backend.JalsahApplication.Dto.Response.PostResponse;
import backend.JalsahApplication.Services.PostService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@Tag(name = "Posts")
public class PostController {

    private final PostService postService;

    @GetMapping
    public PageResponse<PostResponse> list(Authentication auth,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        return postService.list(auth.getName(), page, size);
    }

    @GetMapping("/{id}")
    public PostResponse get(Authentication auth, @PathVariable String id) {
        return postService.get(auth.getName(), id);
    }
}