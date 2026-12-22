package ifpr.edu.br.mooc.security;

import ifpr.edu.br.mooc.exceptions.base.TooManyRequestsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.util.Locale;

/**
 * Limita as tentativas de login por conta e por IP. Os contadores ficam em memória
 * e zeram quando o backend reinicia.
 */
@Service
public class LoginAttemptService {

    static final int MAX_PER_ACCOUNT = 10;
    // Mais alto porque uma escola inteira pode sair pelo mesmo IP
    static final int MAX_PER_IP = 100;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final WindowCounter attempts;

    @Autowired
    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.attempts = new WindowCounter(clock, WINDOW);
    }

    /**
     * Conta a tentativa antes de conferir a senha, para que requisições simultâneas não furem o limite.
     */
    public void registerAttempt(String email, String ip) {
        if (attempts.increment(ipKey(ip)) > MAX_PER_IP || attempts.increment(accountKey(email)) > MAX_PER_ACCOUNT) {
            throw new TooManyRequestsException("Muitas tentativas de login. Aguarde 15 minutos e tente novamente.");
        }
    }

    /**
     * O login certo zera a conta e devolve a tentativa ao IP.
     */
    public void registerSuccess(String email, String ip) {
        clearAccount(email);
        attempts.decrement(ipKey(ip));
    }

    public void clearAccount(String email) {
        attempts.reset(accountKey(email));
    }

    @Scheduled(fixedDelay = 60_000)
    void removeExpired() {
        attempts.removeExpired();
    }

    private static String accountKey(String email) {
        return "conta:" + email.toLowerCase(Locale.ROOT);
    }

    private static String ipKey(String ip) {
        return "ip:" + ip;
    }
}
