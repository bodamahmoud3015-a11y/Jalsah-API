package backend.JalsahApplication.Services;


import backend.JalsahApplication.comon.Enum.FileKind;
import backend.JalsahApplication.comon.exception.ApiException;
import backend.JalsahApplication.comon.exception.ErrorCode;
import backend.JalsahApplication.comon.util.CryptoUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Iterator;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Service
public class FileStorageService {

    private static final Pattern STORED_NAME = Pattern.compile("^[a-f0-9\\-]{36}\\.(jpg|png)$");
    private static final long MAX_PIXELS = 40_000_000L;
    private final Path root;
    private final String publicBaseUrl;
    private final String secret;
    private final long urlTtlSeconds;

    public FileStorageService(@Value("${app.storage.upload-dir}") String uploadDir,
                              @Value("${app.storage.public-base-url}") String publicBaseUrl,
                              @Value("${app.jwt.secret}") String secret,
                              @Value("${app.storage.url-ttl-seconds:600}") long urlTtlSeconds) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.publicBaseUrl = publicBaseUrl.endsWith("/")
                ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1)
                : publicBaseUrl;
        this.secret = secret;
        this.urlTtlSeconds = urlTtlSeconds;
        ImageIO.setUseCache(false);
    }

    public String save(FileKind kind, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_FILE);
        }
        byte[] raw;
        try {
            raw = file.getBytes();
        } catch (IOException e) {
            throw new ApiException(ErrorCode.INVALID_FILE);
        }

        String extension = detectExtension(raw);
        if (extension == null) {
            throw new ApiException(ErrorCode.INVALID_FILE);
        }
        byte[] clean = reencode(raw, extension);

        String name = UUID.randomUUID() + "." + extension;
        Path dir = root.resolve(kind.dir()).normalize();
        Path target = dir.resolve(name).normalize();
        if (!target.startsWith(dir)) {
            throw new ApiException(ErrorCode.INVALID_FILE);
        }
        try {
            Files.createDirectories(dir);
            Files.write(target, clean, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            log.error("Failed to store file", e);
            throw new ApiException(ErrorCode.INTERNAL_ERROR);
        }
        return name;
    }

    public void deleteQuietly(FileKind kind, String name) {
        if (name == null || !STORED_NAME.matcher(name).matches()) {
            return;
        }
        try {
            Files.deleteIfExists(root.resolve(kind.dir()).resolve(name));
        } catch (IOException e) {
            log.warn("Could not delete file {}", name);
        }
    }

    public String url(FileKind kind, String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        if (!STORED_NAME.matcher(name).matches()) {
            return name;
        }
        String base = publicBaseUrl + "/api/files/" + kind.dir() + "/" + name;
        if (!kind.signed()) {
            return base;
        }
        long exp = Instant.now().getEpochSecond() + urlTtlSeconds;
        return base + "?exp=" + exp + "&sig=" + sign(kind, name, exp);
    }

    public boolean verify(FileKind kind, String name, Long exp, String sig) {
        if (name == null || !STORED_NAME.matcher(name).matches()) {
            return false;
        }
        if (!kind.signed()) {
            return true;
        }
        if (exp == null || sig == null || exp < Instant.now().getEpochSecond()) {
            return false;
        }
        return CryptoUtil.constantTimeEquals(sign(kind, name, exp), sig);
    }

    public Path resolve(FileKind kind, String name) {
        if (name == null || !STORED_NAME.matcher(name).matches()) {
            return null;
        }
        Path dir = root.resolve(kind.dir()).normalize();
        Path path = dir.resolve(name).normalize();
        return (path.startsWith(dir) && Files.isRegularFile(path)) ? path : null;
    }

    public String contentType(String name) {
        return name.endsWith(".png") ? "image/png" : "image/jpeg";
    }

    private String sign(FileKind kind, String name, long exp) {
        return CryptoUtil.hmacSha256Hex(secret, "file|" + kind.dir() + "|" + name + "|" + exp);
    }

    private static String detectExtension(byte[] h) {
        if (h.length >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (h.length >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G'
                && h[4] == 0x0D && h[5] == 0x0A && h[6] == 0x1A && h[7] == 0x0A) {
            return "png";
        }
        return null;
    }

    private byte[] reencode(byte[] raw, String extension) {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(raw))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) {
                throw new ApiException(ErrorCode.INVALID_FILE);
            }
            ImageReader reader = readers.next();
            BufferedImage image;
            try {
                reader.setInput(in, true, true);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > MAX_PIXELS) {
                    throw new ApiException(ErrorCode.INVALID_FILE);
                }
                image = reader.read(0);
            } finally {
                reader.dispose();
            }

            if ("jpg".equals(extension)) {
                BufferedImage rgb = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g = rgb.createGraphics();
                g.drawImage(image, 0, 0, Color.WHITE, null);
                g.dispose();
                image = rgb;
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            if (!ImageIO.write(image, extension, out)) {
                throw new ApiException(ErrorCode.INVALID_FILE);
            }
            return out.toByteArray();
        } catch (ApiException e) {
            throw e;
        } catch (IOException | RuntimeException e) {
            throw new ApiException(ErrorCode.INVALID_FILE);
        }
    }
}