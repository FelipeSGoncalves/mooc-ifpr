package ifpr.edu.br.mooc.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import java.time.Duration;
import java.util.Optional;

/**
 * Cria e lê o cookie de sessão. Ele é httpOnly: o JavaScript da página não consegue ler o token.
 */
@Component
public class AuthCookieService {

    public static final String COOKIE_NAME = "jwt_token";

    private final boolean secure;
    private final String domain;

    public AuthCookieService(
            @Value("${server.base-url}") String serverBaseUrl,
            @Value("${auth.cookie.domain:}") String domain
    ) {
        this.secure = serverBaseUrl.startsWith("https://");
        this.domain = domain.isBlank() ? null : domain;
    }

    public ResponseCookie create(String token, long maxAgeSeconds) {
        return build(token, Duration.ofSeconds(maxAgeSeconds));
    }

    public ResponseCookie clear() {
        return build("", Duration.ZERO);
    }

    public Optional<String> read(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, COOKIE_NAME);
        return Optional.ofNullable(cookie).map(Cookie::getValue).filter(value -> !value.isBlank());
    }

    private ResponseCookie build(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .domain(domain)
                .path("/")
                .maxAge(maxAge)
                .build();
    }
}
