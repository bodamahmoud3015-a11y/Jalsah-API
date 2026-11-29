package backend.JalsahApplication.comon.Scurtiy;

import backend.JalsahApplication.comon.exception.ErrorCode;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private record Rule(String name, int perMinute) {
    }

    private static final int MAX_TRACKED = 200_000;

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Rule rule = ruleFor(request);
        if (buckets.size() > MAX_TRACKED) {
            buckets.clear();
        }
        String key = rule.name() + "|" + request.getRemoteAddr();
        Bucket bucket = buckets.computeIfAbsent(key, k -> newBucket(rule.perMinute()));

        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {
            log.warn("Rate limit hit: rule={} ip={} path={}", rule.name(), request.getRemoteAddr(), request.getRequestURI());
            response.setHeader("Retry-After", "60");
            RestAuthenticationEntryPoint.write(response, request, ErrorCode.TOO_MANY_REQUESTS);
        }
    }

    private Rule ruleFor(HttpServletRequest req) {
        String p = req.getRequestURI();
        boolean write = !"GET".equals(req.getMethod());

        if (p.equals("/api/auth/login")) return new Rule("login", 15);
        if (p.equals("/api/auth/refresh")) return new Rule("refresh", 60);
        if (p.startsWith("/api/auth/")) return new Rule("auth", 20);          // register, otp, reset...
        if (p.startsWith("/api/files/")) return new Rule("files", 600);
        if (write && (p.equals("/api/payments") || p.equals("/api/doctors/me")
                || p.equals("/api/account/profile") || p.startsWith("/api/admin/refunds/"))) {
            return new Rule("upload", 20);
        }
        return new Rule("api", 300);
    }

    private Bucket newBucket(int perMinute) {
        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(perMinute)
                        .refillIntervally(perMinute, Duration.ofMinutes(1))
                        .build())
                .build();
    }
}