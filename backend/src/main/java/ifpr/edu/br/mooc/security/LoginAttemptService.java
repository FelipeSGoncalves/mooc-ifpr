package ifpr.edu.br.mooc.security;

import ifpr.edu.br.mooc.exceptions.base.TooManyRequestsException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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

    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    @Autowired
    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    /**
     * Conta a tentativa antes de conferir a senha, para que requisições simultâneas não furem o limite.
     */
    public void registerAttempt(String email, String ip) {
        if (increment(ipKey(ip)) > MAX_PER_IP || increment(accountKey(email)) > MAX_PER_ACCOUNT) {
            throw new TooManyRequestsException("Muitas tentativas de login. Aguarde 15 minutos e tente novamente.");
        }
    }

    /**
     * O login certo zera a conta e devolve a tentativa ao IP.
     */
    public void registerSuccess(String email, String ip) {
        attempts.remove(accountKey(email));
        attempts.computeIfPresent(ipKey(ip), (key, current) ->
                new Attempts(Math.max(0, current.count() - 1), current.expiresAt()));
    }

    @Scheduled(fixedDelay = 60_000)
    void removeExpired() {
        Instant now = clock.instant();
        attempts.values().removeIf(current -> !current.expiresAt().isAfter(now));
    }

    private int increment(String key) {
        Instant now = clock.instant();
        return attempts.compute(key, (k, current) ->
                current == null || !current.expiresAt().isAfter(now)
                        ? new Attempts(1, now.plus(WINDOW))
                        : new Attempts(current.count() + 1, current.expiresAt())
        ).count();
    }

    private static String accountKey(String email) {
        return "conta:" + email.toLowerCase(Locale.ROOT);
    }

    private static String ipKey(String ip) {
        return "ip:" + ip;
    }

    private record Attempts(int count, Instant expiresAt) {}
}
