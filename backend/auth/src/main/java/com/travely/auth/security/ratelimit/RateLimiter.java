package com.travely.auth.security.ratelimit;

import com.travely.auth.exceptions.TooManyRequestsException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class RateLimiter {

    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public void consume(RateLimitRule rule, String subject) {
        Deque<Long> timestamps = timestampsFor(rule, subject);
        long now = System.currentTimeMillis();

        synchronized (timestamps) {
            removeExpired(timestamps, rule, now);
            ensureBelowLimit(timestamps, rule, now);
            timestamps.addLast(now);
        }
    }

    public void ensureAllowed(RateLimitRule rule, String subject) {
        Deque<Long> timestamps = timestampsFor(rule, subject);
        long now = System.currentTimeMillis();

        synchronized (timestamps) {
            removeExpired(timestamps, rule, now);
            ensureBelowLimit(timestamps, rule, now);
        }
    }

    public void record(RateLimitRule rule, String subject) {
        Deque<Long> timestamps = timestampsFor(rule, subject);
        synchronized (timestamps) {
            timestamps.addLast(System.currentTimeMillis());
        }
    }

    public void reset(RateLimitRule rule, String subject) {
        hits.remove(key(rule, subject));
    }

    @Scheduled(fixedRate = 10, timeUnit = TimeUnit.MINUTES)
    public void cleanup() {
        long cutoff = System.currentTimeMillis() - RateLimitRule.LONGEST_WINDOW.toMillis();
        hits.entrySet().removeIf(entry -> {
            synchronized (entry.getValue()) {
                Long last = entry.getValue().peekLast();
                return last == null || last < cutoff;
            }
        });
    }

    private Deque<Long> timestampsFor(RateLimitRule rule, String subject) {
        return hits.computeIfAbsent(key(rule, subject), k -> new ArrayDeque<>());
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