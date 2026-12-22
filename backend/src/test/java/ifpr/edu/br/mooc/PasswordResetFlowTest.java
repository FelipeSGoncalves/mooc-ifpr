package ifpr.edu.br.mooc;

import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.GreenMailUtil;
import com.icegreen.greenmail.util.ServerSetup;
import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.entity.enums.UserRole;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Recuperação de senha com um servidor SMTP de verdade, em memória.
 */
class PasswordResetFlowTest extends IntegrationTest {

    private static final String NEW_PASSWORD = "NovaSenha123";
    private static final Pattern LINK = Pattern.compile("http://localhost:3000/auth/nova-senha#([\\w-]{43})");

    private static final GreenMail SMTP = new GreenMail(new ServerSetup(0, null, ServerSetup.PROTOCOL_SMTP));

    static {
        SMTP.setUser("plataforma@teste.com", "plataforma@teste.com", "senha-de-app");
        SMTP.start();
    }

    @DynamicPropertySource
    static void mail(DynamicPropertyRegistry registry) {
        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> SMTP.getSmtp().getPort());
        registry.add("spring.mail.username", () -> "plataforma@teste.com");
        registry.add("spring.mail.password", () -> "senha-de-app");
        // O STARTTLS continua obrigatório, mas o certificado do servidor de teste é autoassinado
        registry.add("spring.mail.properties.mail.smtp.ssl.trust", () -> "*");
        registry.add("spring.mail.properties.mail.smtp.ssl.checkserveridentity", () -> "false");
    }

    @BeforeEach
    void clearInbox() throws Exception {
        SMTP.purgeEmailFromAllMailboxes();
    }

    @AfterAll
    static void stopSmtp() {
        SMTP.stop();
    }

    @Test
    void linkTrocaASenhaUmaVezEEncerraAsSessoesAbertas() throws Exception {
        User student = createUser(UserRole.STUDENT);
        var oldSession = sessionOf(student);
        // O token guarda só os segundos
        Thread.sleep(1100);

        String token = requestToken(student.getEmail());
        assertFalse(jdbc.queryForObject("SELECT token_hash FROM recuperacao_senha WHERE usuario_id = ?",
                String.class, student.getId()).contains(token));
        confirm(token, NEW_PASSWORD).andExpect(status().isNoContent());

        login(student.getEmail(), PASSWORD).andExpect(status().isUnauthorized());
        login(student.getEmail(), NEW_PASSWORD).andExpect(status().isOk());
        mockMvc.perform(get("/users/me").cookie(oldSession)).andExpect(status().isUnauthorized());
        call(HttpMethod.GET, "/users/me", student, null).andExpect(status().isOk());

        confirm(token, "OutraSenha123").andExpect(status().isBadRequest());
    }

    @Test
    void emailSaiComRemetenteEDestinatarioCertos() throws Exception {
        User student = createUser(UserRole.STUDENT);
        MimeMessage message = requestMail(student.getEmail().toUpperCase(Locale.ROOT));

        assertEquals("Grallia <plataforma@teste.com>", message.getFrom()[0].toString());
        assertEquals(student.getEmail(), message.getAllRecipients()[0].toString());
        assertEquals("Crie uma nova senha na Grallia", message.getSubject());
    }

    @Test
    void pedidoNovoCancelaOLinkAnterior() throws Exception {
        User student = createUser(UserRole.STUDENT);
        String first = requestToken(student.getEmail());
        SMTP.purgeEmailFromAllMailboxes();
        String second = requestToken(student.getEmail());

        confirm(first, NEW_PASSWORD).andExpect(status().isBadRequest());
        confirm(second, NEW_PASSWORD).andExpect(status().isNoContent());
    }

    @Test
    void recusaLinkVencidoESenhaFraca() throws Exception {
        User student = createUser(UserRole.STUDENT);
        String token = requestToken(student.getEmail());

        confirm(token, "fraca").andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.password").exists());
        confirm(token, "Aa1" + "x".repeat(70)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("A senha deve ter no máximo 72 caracteres"));

        jdbc.update("UPDATE recuperacao_senha SET expira_em = now() - interval '1 second' WHERE usuario_id = ?",
                student.getId());
        confirm(token, NEW_PASSWORD).andExpect(status().isBadRequest());
        login(student.getEmail(), PASSWORD).andExpect(status().isOk());
    }

    @Test
    void contaInexistenteOuDesativadaRespondeIgualENaoRecebeEmail() throws Exception {
        User inactive = createUser(UserRole.STUDENT);
        inactive.setActive(false);
        userRepository.save(inactive);

        request("ninguem@teste.com").andExpect(status().isAccepted());
        request(inactive.getEmail()).andExpect(status().isAccepted());

        assertFalse(SMTP.waitForIncomingEmail(1500, 1));
    }

    @Test
    void contaDesativadaDepoisDoPedidoNaoTrocaASenha() throws Exception {
        User student = createUser(UserRole.STUDENT);
        String token = requestToken(student.getEmail());
        jdbc.update("UPDATE usuario SET ativo = false WHERE id = ?", student.getId());

        confirm(token, NEW_PASSWORD).andExpect(status().isBadRequest());
    }

    @Test
    void limitaPedidosMesmoSemConta() throws Exception {
        for (int i = 0; i < 3; i++) {
            request("limite@teste.com").andExpect(status().isAccepted());
        }
        request("limite@teste.com").andExpect(status().isTooManyRequests());
    }

    @Test
    void novaSenhaLiberaContaBloqueadaPorTentativas() throws Exception {
        User student = createUser(UserRole.STUDENT);
        for (int i = 0; i < 10; i++) {
            login(student.getEmail(), "errada").andExpect(status().isUnauthorized());
        }
        login(student.getEmail(), PASSWORD).andExpect(status().isTooManyRequests());

        confirm(requestToken(student.getEmail()), NEW_PASSWORD).andExpect(status().isNoContent());
        login(student.getEmail(), NEW_PASSWORD).andExpect(status().isOk());
    }

    private String requestToken(String email) throws Exception {
        String body = GreenMailUtil.getWholeMessage(requestMail(email))
                .replace("=\r\n", "").replace("=3D", "=");
        Matcher matcher = LINK.matcher(body);
        assertTrue(matcher.find(), "o e-mail deve trazer o link: " + body);
        return matcher.group(1);
    }

    private MimeMessage requestMail(String email) throws Exception {
        request(email).andExpect(status().isAccepted());
        assertTrue(SMTP.waitForIncomingEmail(10_000, 1), "o e-mail deve chegar");
        return SMTP.getReceivedMessages()[0];
    }

    private ResultActions request(String email) throws Exception {
        return call(HttpMethod.POST, "/auth/password-reset", null, Map.of("email", email));
    }

    private ResultActions confirm(String token, String password) throws Exception {
        return call(HttpMethod.POST, "/auth/password-reset/confirm", null, Map.of("token", token, "password", password));
    }

    private ResultActions login(String email, String password) throws Exception {
        return call(HttpMethod.POST, "/auth/login", null, Map.of("email", email, "password", password));
    }
}
