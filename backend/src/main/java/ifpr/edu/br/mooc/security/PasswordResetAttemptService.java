package ifpr.edu.br.mooc.security;

import ifpr.edu.br.mooc.exceptions.base.TooManyRequestsException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.util.Locale;

/**
 * Limita os pedidos de nova senha, para ninguém encher a caixa de entrada de outra pessoa
 * nem gastar a cota diária de envio do provedor de e-mail.
 */
@Service
public class PasswordResetAttemptService {

    static final int MAX_PER_EMAIL = 3;
    static final int MAX_PER_IP = 30;

    private final WindowCounter attempts = new WindowCounter(Clock.systemUTC(), Duration.ofHours(1));

    /**
     * Conta também e-mails sem cadastro, para que o limite não revele quem tem conta.
     */
    public void registerAttempt(String email, String ip) {
        if (attempts.increment("ip:" + ip) > MAX_PER_IP
                || attempts.increment("email:" + email.toLowerCase(Locale.ROOT)) > MAX_PER_EMAIL) {
            throw new TooManyRequestsException("Muitos pedidos de nova senha. Aguarde uma hora e tente novamente.");
        }
    }

    @Scheduled(fixedDelay = 60_000)
    void removeExpired() {
        attempts.removeExpired();
    }
}
