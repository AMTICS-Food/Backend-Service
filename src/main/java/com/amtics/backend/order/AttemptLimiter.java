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
}
