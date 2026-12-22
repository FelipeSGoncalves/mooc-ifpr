package ifpr.edu.br.mooc.security;

import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import ifpr.edu.br.mooc.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final JwtUtils jwtUtils = new JwtUtils();
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(
            jwtUtils, new AuthCookieService("http://localhost:8080", ""), userRepository);

    private final User user = User.builder()
            .id(1L).email("aluno@x.com").fullName("Aluno").userRole(UserRole.STUDENT).active(true).build();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", Base64.getEncoder().encodeToString(new byte[48]));
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationHours", 12L);
        ReflectionTestUtils.setField(jwtUtils, "jwtIssuer", "teste");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void autenticaPeloCookie() throws Exception {
        assertEquals("aluno@x.com", ((JwtUserPrincipal) run(jwtUtils.generateToken(user)).getPrincipal()).getEmail());
    }

    @Test
    void recusaUsuarioDesativadoComTokenAindaValido() throws Exception {
        String token = jwtUtils.generateToken(user);
        user.setActive(false);
        assertNull(run(token));
    }

    @Test
    void tokenInvalidoSegueComoAnonimo() throws Exception {
        assertNull(run("abc.def.ghi"));
    }

    @Test
    void usaOPerfilAtualDoBanco() throws Exception {
        String token = jwtUtils.generateToken(user);
        user.setUserRole(UserRole.ADMIN);
        assertEquals("ROLE_ADMIN", run(token).getAuthorities().iterator().next().getAuthority());
    }

    private Authentication run(String token) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie(AuthCookieService.COOKIE_NAME, token));
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(request, new MockHttpServletResponse(), chain);
        assertNotNull(chain.getRequest(), "a requisição deve seguir adiante");
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
