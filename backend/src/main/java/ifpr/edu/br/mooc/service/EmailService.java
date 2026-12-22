package ifpr.edu.br.mooc.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

/**
 * Envia e-mails pelo servidor SMTP do .env (docs/email.md). Sem usuário e senha, o envio fica desligado.
 */
@Service
@Slf4j
public class EmailService {

    private final JavaMailSenderImpl mailSender;
    private final String from;
    private final String brandName;

    public EmailService(
            JavaMailSenderImpl mailSender,
            @Value("${mail.from}") String from,
            @Value("${brand.name}") String brandName
    ) {
        this.mailSender = mailSender;
        this.from = from.isBlank() ? mailSender.getUsername() : from;
        this.brandName = brandName;
    }

    public boolean isEnabled() {
        return hasText(mailSender.getUsername()) && hasText(mailSender.getPassword());
    }

    public void send(String to, String subject, String text, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(from, brandName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(text, html);
            mailSender.send(message);
        } catch (MessagingException | UnsupportedEncodingException e) {
            throw new IllegalStateException("Não foi possível montar o e-mail", e);
        }
    }

    /**
     * Confere a configuração ao iniciar, para um erro de senha aparecer no log antes do primeiro envio.
     */
    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void checkConnection() {
        if (!isEnabled()) {
            log.info("E-mail desligado: defina MAIL_USERNAME e MAIL_PASSWORD para ligar a recuperação de senha");
            return;
        }
        String server = mailSender.getHost() + ":" + mailSender.getPort();
        try {
            mailSender.testConnection();
            log.info("E-mail pronto: conectado a {} como {}", server, mailSender.getUsername());
        } catch (MessagingException e) {
            log.error("E-mail com problema: {} recusou a conexão ou a senha. {}", server, e.getMessage());
        }
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
