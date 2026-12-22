package ifpr.edu.br.mooc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import ifpr.edu.br.mooc.repository.UserRepository;
import ifpr.edu.br.mooc.security.AuthCookieService;
import ifpr.edu.br.mooc.security.JwtUtils;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base dos testes que passam pela API inteira, com um PostgreSQL real criado pelo Testcontainers.
 * O contexto e o banco são compartilhados entre as classes, então cada teste cria os próprios dados.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegrationTest {

    protected static final String PASSWORD = "Senha1234";
    protected static final int LESSON_SECONDS = 100;

    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    private static final AtomicLong SEQUENCE = new AtomicLong(10_000_000_000L);

    static {
        POSTGRES.start();
    }

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected ObjectMapper objectMapper;
    @Autowired
    protected UserRepository userRepository;
    @Autowired
    protected JdbcTemplate jdbc;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtils jwtUtils;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) throws IOException {
        Path dir = Files.createTempDirectory("mooc-test");
        registry.add("jwt.secret", () -> "c2VncmVkby1kZS10ZXN0ZS1jb20tbWFpcy1kZS0zMi1ieXRlcw==");
        registry.add("crypto.keys.storage-path", () -> dir.resolve("keys").toString());
        registry.add("file.storage.base-path", () -> dir.resolve("uploads").toString());
    }

    protected User createUser(UserRole role) {
        long number = SEQUENCE.incrementAndGet();
        return userRepository.save(User.builder()
                .fullName("Usuário " + number)
                .cpf(String.valueOf(number))
                .birthDate(LocalDate.of(2000, 1, 1))
                .email("usuario" + number + "@teste.com")
                .password(passwordEncoder.encode(PASSWORD))
                .active(true)
                .userRole(role)
                .build());
    }

    protected Cookie sessionOf(User user) {
        return new Cookie(AuthCookieService.COOKIE_NAME, jwtUtils.generateToken(user));
    }

    /**
     * Faz a requisição como o usuário informado, ou como visitante se ele for nulo.
     */
    protected ResultActions call(HttpMethod method, String path, User user, Object body) throws Exception {
        MockHttpServletRequestBuilder builder = request(method, path);
        if (user != null) {
            builder.cookie(sessionOf(user));
        }
        if (body != null) {
            builder.contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(body));
        }
        return mockMvc.perform(builder);
    }

    protected JsonNode json(ResultActions result) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    protected long createCourse(User admin, int lessons) throws Exception {
        long courseId = json(call(HttpMethod.POST, "/courses", admin, Map.of(
                "nome", "Curso de teste",
                "descricao", "Descrição",
                "areaConhecimentoId", 1,
                "campusId", 1,
                "nomeProfessor", "Professora",
                "cargaHoraria", 40
        )).andExpect(status().isCreated())).get("id").asLong();

        for (int i = 1; i <= lessons; i++) {
            addLesson(admin, courseId, "Aula número " + i);
        }

        call(HttpMethod.PATCH, "/courses/" + courseId, admin, Map.of("visivel", true)).andExpect(status().isOk());
        return courseId;
    }

    protected void addLesson(User admin, long courseId, String title) throws Exception {
        call(HttpMethod.POST, "/courses/" + courseId + "/lessons", admin, Map.of(
                "titulo", title,
                "descricao", "Descrição",
                "urlVideo", "https://www.youtube.com/watch?v=abc",
                "duracaoSegundos", LESSON_SECONDS
        )).andExpect(status().isCreated());
    }

    protected long enroll(User student, long courseId) throws Exception {
        return json(call(HttpMethod.POST, "/enrollments", student, Map.of("cursoId", courseId))
                .andExpect(status().isCreated())).get("id").asLong();
    }

    protected void completeLesson(User student, long enrollmentId, long lessonId) throws Exception {
        reportWatchTime(student, enrollmentId, lessonId, 0);
        letTimePass(enrollmentId, lessonId, LESSON_SECONDS);
        reportWatchTime(student, enrollmentId, lessonId, LESSON_SECONDS);
    }

    protected JsonNode reportWatchTime(User student, long enrollmentId, long lessonId, int seconds) throws Exception {
        return json(call(HttpMethod.POST, "/enrollments/" + enrollmentId + "/lessons/" + lessonId + "/watch-time",
                student, Map.of("segundosAssistidos", seconds)).andExpect(status().isOk()));
    }

    protected ResultActions markLesson(User student, long enrollmentId, long lessonId, boolean completed)
            throws Exception {
        return call(HttpMethod.POST, "/enrollments/" + enrollmentId + "/lessons/" + lessonId + "/progress",
                student, Map.of("concluido", completed));
    }

    /**
     * Recua o último envio de tempo assistido, para o teste não precisar esperar.
     */
    protected void letTimePass(long enrollmentId, long lessonId, int seconds) {
        jdbc.update("""
                UPDATE progresso_aula SET ultimo_registro_em = ultimo_registro_em - make_interval(secs => ?)
                WHERE inscricao_id = ? AND aula_id = ?
                """, seconds, enrollmentId, lessonId);
    }

    protected JsonNode course(User user, long courseId) throws Exception {
        return json(call(HttpMethod.GET, "/courses/" + courseId, user, null).andExpect(status().isOk()));
    }
}
