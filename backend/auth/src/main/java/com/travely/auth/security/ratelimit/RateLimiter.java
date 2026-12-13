package com.travely.auth.security.ratelimit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.travely.auth.exceptions.TooManyRequestsException;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;

@Component
public class RateLimiter {

    static final long MAX_KEYS = 100_000;

    private final Cache<String, Deque<Long>> hits = Caffeine.newBuilder()
            .maximumSize(MAX_KEYS)
            .expireAfterAccess(RateLimitRule.LONGEST_WINDOW)
            .build();

    public void consume(RateLimitRule rule, String subject) {
        Deque<Long> timestamps = hits.get(key(rule, subject), k -> new ArrayDeque<>());
        long now = System.currentTimeMillis();

        synchronized (timestamps) {
            removeExpired(timestamps, rule, now);
            ensureBelowLimit(timestamps, rule, now);
            timestamps.addLast(now);
        }
    }

    public void ensureAllowed(RateLimitRule rule, String subject) {
        Deque<Long> timestamps = hits.getIfPresent(key(rule, subject));
        if (timestamps == null) {
            return;
        }
        long now = System.currentTimeMillis();

        synchronized (timestamps) {
            removeExpired(timestamps, rule, now);
            ensureBelowLimit(timestamps, rule, now);
        }
    }

    public void record(RateLimitRule rule, String subject) {
        Deque<Long> timestamps = hits.get(key(rule, subject), k -> new ArrayDeque<>());
        synchronized (timestamps) {
            timestamps.addLast(System.currentTimeMillis());
        }
    }

    public void reset(RateLimitRule rule, String subject) {
        Deque<Long> timestamps = hits.getIfPresent(key(rule, subject));
        if (timestamps != null) {
            synchronized (timestamps) {
                timestamps.clear();
            }
        }
    }

    private void removeExpired(Deque<Long> timestamps, RateLimitRule rule, long now) {
        long windowStart = now - rule.window().toMillis();
        while (!timestamps.isEmpty() && timestamps.peekFirst() <= windowStart) {
            timestamps.pollFirst();
        }
    }

    private void ensureBelowLimit(Deque<Long> timestamps, RateLimitRule rule, long now) {
        if (timestamps.size() >= rule.limit()) {
            long oldest = timestamps.peekFirst();
            long retryAfterMillis = oldest + rule.window().toMillis() - now;
            throw new TooManyRequestsException(Math.max(1, (retryAfterMillis + 999) / 1000));
        }
    }

    private String key(RateLimitRule rule, String subject) {
        return rule.name() + ":" + subject;
    }
}