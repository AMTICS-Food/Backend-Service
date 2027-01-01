package com.amtics.backend.order;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

// Stops code guessing: 5 wrong codes locks that owner for 5 minutes. In memory, single server only
@Component
public class AttemptLimiter {
    private record Failures(
            int count,
            Instant since)
    {}
    private static final Duration WINDOW = Duration.ofMinutes(5);
    private final Map<Long, Failures> failures = new ConcurrentHashMap<>();

    public boolean blocked(Long ownerId) {
        Failures f = failures.get(ownerId);
        return f != null && f.count() >= 5 && f.since().plus(WINDOW).isAfter(Instant.now());
    }

    public void failed(Long ownerId) {
        failures.merge(ownerId, new Failures(1, Instant.now()), (old, fresh) ->
                old.since().plus(WINDOW).isBefore(fresh.since()) ? fresh : new Failures(old.count() + 1, old.since()));
    }

    public void reset(Long ownerId) {
        failures.remove(ownerId);
    }
}
