package backend.JalsahApplication.comon.exception;



import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path,
        Map<String, String> errors
) {
    public static ApiError of(ErrorCode code, String message, String path, Map<String, String> errors) {
        return new ApiError(Instant.now(), code.getStatus().value(), code.name(), message, path, errors);
    }
}