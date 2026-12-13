package com.travely.auth.security.ratelimit;

import com.travely.auth.exceptions.TooManyRequestsException;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class RateLimiterTest {

    private static final RateLimitRule THREE_PER_MINUTE =
            new RateLimitRule("test", 3, Duration.ofMinutes(1));

    @Test
    void allowsRequestsUpToTheLimit() {
        RateLimiter limiter = new RateLimiter();
        assertDoesNotThrow(() -> {
            limiter.consume(THREE_PER_MINUTE, "1.2.3.4");
            limiter.consume(THREE_PER_MINUTE, "1.2.3.4");
            limiter.consume(THREE_PER_MINUTE, "1.2.3.4");
        });
    }

    @Test
    void blocksRequestsAboveTheLimit() {
        RateLimiter limiter = new RateLimiter();
        for (int i = 0; i < 3; i++) {
            limiter.consume(THREE_PER_MINUTE, "1.2.3.4");
        }

        TooManyRequestsException ex = assertThrows(TooManyRequestsException.class,
                () -> limiter.consume(THREE_PER_MINUTE, "1.2.3.4"));
        assertTrue(ex.getRetryAfterSeconds() > 0 && ex.getRetryAfterSeconds() <= 60);
    }

    @Test
    void countsSubjectsSeparately() {
        RateLimiter limiter = new RateLimiter();
        for (int i = 0; i < 3; i++) {
            limiter.consume(THREE_PER_MINUTE, "1.2.3.4");
        }
        assertDoesNotThrow(() -> limiter.consume(THREE_PER_MINUTE, "5.6.7.8"));
    }

    @Test
    void ensureAllowedDoesNotCountTheRequest() {
        RateLimiter limiter = new RateLimiter();
        for (int i = 0; i < 10; i++) {
            limiter.ensureAllowed(THREE_PER_MINUTE, "user@test.com");
        }
        assertDoesNotThrow(() -> limiter.ensureAllowed(THREE_PER_MINUTE, "user@test.com"));
    }

    @Test
    void resetClearsHistory() {
        RateLimiter limiter = new RateLimiter();
        for (int i = 0; i < 3; i++) {
            limiter.record(THREE_PER_MINUTE, "user@test.com");
        }
        limiter.reset(THREE_PER_MINUTE, "user@test.com");
        assertDoesNotThrow(() -> limiter.ensureAllowed(THREE_PER_MINUTE, "user@test.com"));
    }
}
