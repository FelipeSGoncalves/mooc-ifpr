package ifpr.edu.br.mooc.service;

import ifpr.edu.br.mooc.entity.PasswordReset;
import ifpr.edu.br.mooc.entity.User;
import ifpr.edu.br.mooc.exceptions.base.BadRequestException;
import ifpr.edu.br.mooc.exceptions.base.ServiceUnavailableException;
import ifpr.edu.br.mooc.repository.PasswordResetRepository;
import ifpr.edu.br.mooc.repository.UserRepository;
import ifpr.edu.br.mooc.security.LoginAttemptService;
import ifpr.edu.br.mooc.security.PasswordResetAttemptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskExecutor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private static final Duration VALIDITY = Duration.ofMinutes(30);

    private final UserRepository userRepository;
    private final PasswordResetRepository passwordResetRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final PasswordResetAttemptService attemptService;
    private final LoginAttemptService loginAttemptService;
    private final TaskExecutor applicationTaskExecutor;
    private final SecureRandom random = new SecureRandom();

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    @Value("${brand.name}")
    private String brandName;

    /**
     * A busca e o envio acontecem depois da resposta. Assim, nem o conteúdo nem o tempo
     * dela revelam se o e-mail tem conta.
     */
    public void request(String email, String clientIp) {
        if (!emailService.isEnabled()) {
            throw new ServiceUnavailableException(
                    "A recuperação de senha por e-mail não está ativada. Fale com o administrador da plataforma.");
        }
        attemptService.registerAttempt(email, clientIp);

        applicationTaskExecutor.execute(() -> userRepository.findAllByEmailIgnoreCaseAndActiveTrue(email).forEach(this::sendLink));
    }

    @Transactional
    public void confirm(String token, String newPassword) {
        PasswordReset reset = passwordResetRepository.findByTokenHash(hash(token))
                .filter(found -> found.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(PasswordResetService::invalidLink);
        User user = userRepository.findById(reset.getUserId())
                .filter(User::getActive)
                .orElseThrow(PasswordResetService::invalidLink);

        user.changePassword(passwordEncoder.encode(newPassword));
        passwordResetRepository.delete(reset);
        // Quem errou a senha até ser bloqueado precisa conseguir entrar com a nova
        loginAttemptService.clearAccount(user.getEmail());
        log.info("Password reset for user id: {}", user.getId());
    }

    private void sendLink(User user) {
        try {
            String token = newToken();
            passwordResetRepository.replace(user.getId(), hash(token), Instant.now().plus(VALIDITY));

            // Depois do "#", o código não vai para o servidor do site nem para os logs dele
            String link = frontendBaseUrl + "/auth/nova-senha#" + token;
            emailService.send(user.getEmail(), "Crie uma nova senha na " + brandName,
                    textBody(user.getEmail(), link), htmlBody(user.getEmail(), link));
            log.info("Password reset link sent to user id: {}", user.getId());
        } catch (RuntimeException e) {
            log.error("Failed to send password reset link to user id: {}. {}", user.getId(), e.getMessage());
        }
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static BadRequestException invalidLink() {
        return new BadRequestException("Este link não vale mais. Peça um novo e use o e-mail mais recente.");
    }

    // O nome do usuário fica fora do e-mail: qualquer pessoa pode cadastrar o endereço de outra com um texto no nome
    private String textBody(String email, String link) {
        return """
                Olá!

                Recebemos um pedido para criar uma nova senha para a conta %s na %s.

                Abra este link para escolher a nova senha. Ele vale por %d minutos e só funciona uma vez:
                %s

                Se não foi você, ignore este e-mail. Sua senha continua a mesma.
                """.formatted(email, brandName, VALIDITY.toMinutes(), link);
    }

    private String htmlBody(String email, String link) {
        String brand = HtmlUtils.htmlEscape(brandName, "UTF-8");
        String url = HtmlUtils.htmlEscape(link, "UTF-8");
        return """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <body style="margin:0;padding:24px;background:#f5f7fa;font-family:Arial,sans-serif;color:#14233f">
                  <div style="max-width:480px;margin:0 auto;padding:32px;background:#ffffff;border-radius:8px">
                    <h1 style="margin:0 0 24px;font-size:22px;color:#0b1730">%s</h1>
                    <p style="font-size:16px;line-height:1.5">Recebemos um pedido para criar uma nova senha para a conta <strong>%s</strong>.</p>
                    <p style="margin:28px 0">
                      <a href="%s" style="display:inline-block;padding:12px 24px;background:#1f5fc4;color:#ffffff;border-radius:6px;font-size:16px;text-decoration:none">Criar nova senha</a>
                    </p>
                    <p style="font-size:14px;line-height:1.5;color:#595959">O link vale por %d minutos e só funciona uma vez. Se o botão não abrir, copie este endereço no navegador:<br><span style="word-break:break-all">%s</span></p>
                    <p style="font-size:14px;line-height:1.5;color:#595959">Se não foi você, ignore este e-mail. Sua senha continua a mesma.</p>
                  </div>
                </body>
                </html>
                """.formatted(brand, HtmlUtils.htmlEscape(email, "UTF-8"), url, VALIDITY.toMinutes(), url);
    }
}
