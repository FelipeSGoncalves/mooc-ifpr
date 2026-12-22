package ifpr.edu.br.mooc.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Conta usos por chave dentro de uma janela de tempo. Fica em memória e zera quando o backend reinicia.
 */
class WindowCounter {

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final Clock clock;
    private final Duration window;

    WindowCounter(Clock clock, Duration window) {
        this.clock = clock;
        this.window = window;
    }

    int increment(String key) {
        Instant now = clock.instant();
        return entries.compute(key, (k, current) ->
                current == null || !current.expiresAt().isAfter(now)
                        ? new Entry(1, now.plus(window))
                        : new Entry(current.count() + 1, current.expiresAt())
        ).count();
    }

    void decrement(String key) {
        entries.computeIfPresent(key, (k, current) ->
                new Entry(Math.max(0, current.count() - 1), current.expiresAt()));
    }

    void reset(String key) {
        entries.remove(key);
    }

    void removeExpired() {
        Instant now = clock.instant();
        entries.values().removeIf(current -> !current.expiresAt().isAfter(now));
    }

    private record Entry(int count, Instant expiresAt) {}
}
