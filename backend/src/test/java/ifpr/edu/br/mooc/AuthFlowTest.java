package ifpr.edu.br.mooc;

import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.ResultActions;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthFlowTest extends IntegrationTest {

    @Test
    void cadastroCriaAlunoQueConsegueEntrar() throws Exception {
        Map<String, Object> form = registration("52998224725", "cadastro@teste.com");
        // Tentar virar admin pelo cadastro não pode funcionar
        form.put("userRole", "ADMIN");
        form.put("role", "ADMIN");

        call(HttpMethod.POST, "/users/register", null, form).andExpect(status().isCreated());

        login("cadastro@teste.com", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly("jwt_token", true))
                .andExpect(jsonPath("$.user.role").value("STUDENT"));

        call(HttpMethod.POST, "/users/register", null, registration("11144477735", "cadastro@teste.com"))
                .andExpect(status().isConflict());
        call(HttpMethod.POST, "/users/register", null, registration("52998224725", "outro@teste.com"))
                .andExpect(status().isConflict());
    }

    @Test
    void cadastroRecusaCpfInvalidoESenhaFraca() throws Exception {
        Map<String, Object> form = registration("12345678900", "invalido@teste.com");
        form.put("password", "fraca");

        call(HttpMethod.POST, "/users/register", null, form)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.cpf").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void loginRecusaSenhaErrada() throws Exception {
        User student = createUser(UserRole.STUDENT);

        login(student.getEmail(), "errada")
                .andExpect(status().isUnauthorized())
                .andExpect(cookie().doesNotExist("jwt_token"));
    }

    @Test
    void loginBloqueiaDepoisDeMuitasTentativas() throws Exception {
        User student = createUser(UserRole.STUDENT);
        for (int i = 0; i < 10; i++) {
            login(student.getEmail(), "errada").andExpect(status().isUnauthorized());
        }

        login(student.getEmail(), PASSWORD)
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message", containsString("Muitas tentativas")));
    }

    @Test
    void desativarAlunoEncerraASessaoEImpedeNovoLogin() throws Exception {
        User admin = createUser(UserRole.ADMIN);
        User student = createUser(UserRole.STUDENT);
        call(HttpMethod.GET, "/users/me", student, null).andExpect(status().isOk());

        call(HttpMethod.PATCH, "/users/" + student.getId() + "/status", admin, Map.of("active", false))
                .andExpect(status().isOk());

        call(HttpMethod.GET, "/users/me", student, null).andExpect(status().isUnauthorized());
        call(HttpMethod.GET, "/auth/session", student, null)
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("jwt_token", 0));
        login(student.getEmail(), PASSWORD).andExpect(status().is4xxClientError());
    }

    @Test
    void sairApagaOCookie() throws Exception {
        call(HttpMethod.POST, "/auth/logout", createUser(UserRole.STUDENT), null)
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("jwt_token", 0));
    }

    @Test
    void areaDoAdminRecusaAlunoEVisitante() throws Exception {
        assertAdminAreaRefuses(createUser(UserRole.STUDENT), HttpStatus.FORBIDDEN);
        assertAdminAreaRefuses(null, HttpStatus.UNAUTHORIZED);
    }

    @Test
    void semEmailConfiguradoARecuperacaoDeSenhaAvisaEOLoginFunciona() throws Exception {
        User student = createUser(UserRole.STUDENT);

        call(HttpMethod.POST, "/auth/password-reset", null, Map.of("email", student.getEmail()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message", containsString("não está ativada")));
        login(student.getEmail(), PASSWORD).andExpect(status().isOk());
    }

    private void assertAdminAreaRefuses(User user, HttpStatus expected) throws Exception {
        int code = expected.value();
        call(HttpMethod.GET, "/users", user, null).andExpect(status().is(code));
        call(HttpMethod.GET, "/certificate-requests", user, null).andExpect(status().is(code));
        call(HttpMethod.PATCH, "/admin/auto-approve", user, Map.of("enabled", true)).andExpect(status().is(code));
    }

    private ResultActions login(String email, String password) throws Exception {
        return call(HttpMethod.POST, "/auth/login", null, Map.of("email", email, "password", password));
    }

    private Map<String, Object> registration(String cpf, String email) {
        return new HashMap<>(Map.of(
                "fullName", "Aluno Novo",
                "cpf", cpf,
                "birthDate", "2000-01-01",
                "email", email,
                "password", PASSWORD
        ));
    }
}
