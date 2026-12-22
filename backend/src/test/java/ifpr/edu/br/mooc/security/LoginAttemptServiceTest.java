package ifpr.edu.br.mooc.security;

import ifpr.edu.br.mooc.exceptions.base.TooManyRequestsException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginAttemptServiceTest {

    private final MutableClock clock = new MutableClock();
    private final LoginAttemptService service = new LoginAttemptService(clock);

    @Test
    void bloqueiaContaDepoisDoLimiteMesmoTrocandoDeIp() {
        for (int i = 0; i < LoginAttemptService.MAX_PER_ACCOUNT; i++) {
            service.registerAttempt("aluno@x.com", "10.0.0." + i);
        }
        assertThrows(TooManyRequestsException.class, () -> service.registerAttempt("ALUNO@x.com", "10.0.1.1"));
        assertDoesNotThrow(() -> service.registerAttempt("outro@x.com", "10.0.1.1"));
    }

    @Test
    void bloqueiaIpQueTentaMuitasContas() {
        for (int i = 0; i < LoginAttemptService.MAX_PER_IP; i++) {
            service.registerAttempt("aluno" + i + "@x.com", "10.0.0.1");
        }
        assertThrows(TooManyRequestsException.class, () -> service.registerAttempt("novo@x.com", "10.0.0.1"));
        assertDoesNotThrow(() -> service.registerAttempt("novo@x.com", "10.0.0.2"));
    }

    @Test
    void liberaDepoisDaJanela() {
        for (int i = 0; i < LoginAttemptService.MAX_PER_ACCOUNT; i++) {
            service.registerAttempt("aluno@x.com", "10.0.0.1");
        }
        clock.now = clock.now.plus(LoginAttemptService.WINDOW);
        assertDoesNotThrow(() -> service.registerAttempt("aluno@x.com", "10.0.0.1"));
    }

    @Test
    void loginCertoZeraAContaENaoGastaOLimiteDoIp() {
        for (int i = 0; i < LoginAttemptService.MAX_PER_IP * 2; i++) {
            service.registerAttempt("aluno@x.com", "10.0.0.1");
            service.registerSuccess("aluno@x.com", "10.0.0.1");
        }
        assertDoesNotThrow(() -> service.registerAttempt("aluno@x.com", "10.0.0.1"));
    }

    private static class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-01-01T00:00:00Z");

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
