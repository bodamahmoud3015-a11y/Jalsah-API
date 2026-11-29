package backend.JalsahApplication.Controller;


import backend.JalsahApplication.Services.FileStorageService;
import backend.JalsahApplication.comon.Enum.FileKind;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;

@Hidden
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService storage;

    @GetMapping("/{kind}/{name}")
    public ResponseEntity<Resource> get(@PathVariable String kind,
                                        @PathVariable String name,
                                        @RequestParam(required = false) Long exp,
                                        @RequestParam(required = false) String sig) {
        FileKind fileKind = FileKind.fromDir(kind);
        if (fileKind == null || !storage.verify(fileKind, name, exp, sig)) {
            throw new ApiException(ErrorCode.NOT_FOUND);
        }
        Path path = storage.resolve(fileKind, name);
        if (path == null) {
            throw new ApiException(ErrorCode.NOT_FOUND);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(storage.contentType(name)))
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .header(HttpHeaders.CACHE_CONTROL, fileKind.signed() ? "private, max-age=300" : "public, max-age=3600")
                .body(new FileSystemResource(path));
    }
}
