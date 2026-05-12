package com.medical.device.security;

import com.medical.device.common.BizException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SimpleRateLimiter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public void check(
            String key,
            int capacity,
            Duration window,
            String errorMessage
    ) {
        long now = System.currentTimeMillis();
        long windowMillis = window.toMillis();
        Bucket bucket = buckets.computeIfAbsent(
                key,
                ignored -> new Bucket(now + windowMillis)
        );

        synchronized (bucket) {
            if (now >= bucket.resetAt) {
                bucket.count = 0;
                bucket.resetAt = now + windowMillis;
            }

            bucket.count++;
            if (bucket.count > capacity) {
                throw new BizException(429, errorMessage);
            }
        }

        cleanupExpiredBuckets(now);
    }

    private void cleanupExpiredBuckets(long now) {
        if (buckets.size() < 512) {
            return;
        }

        buckets.entrySet().removeIf(entry -> now > entry.getValue().resetAt);
    }

    private static class Bucket {

        private int count;
        private long resetAt;

        private Bucket(long resetAt) {
            this.resetAt = resetAt;
        }
    }
}
