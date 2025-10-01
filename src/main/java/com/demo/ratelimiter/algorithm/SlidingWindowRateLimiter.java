package com.demo.ratelimiter.algorithm;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Sliding Window Log Algorithm
 * Maintains log of request timestamps. More accurate than fixed window.
 * Uses sorted set in Redis with timestamp as score.
 */
@Component("slidingWindow")
public class SlidingWindowRateLimiter implements RateLimiter {

    private final RedisTemplate<String, String> redisTemplate;

    public SlidingWindowRateLimiter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean tryAcquire(String key, int limit, int windowSeconds) {
        String logKey = "sliding_window:" + key;
        long now = System.currentTimeMillis();
        long windowStart = now - (windowSeconds * 1000L);

        // Remove old entries outside the window
        redisTemplate.opsForZSet().removeRangeByScore(logKey, 0, windowStart);

        // Count entries in current window
        Long count = redisTemplate.opsForZSet().count(logKey, windowStart, now);

        if (count == null || count < limit) {
            // Add current request timestamp
            redisTemplate.opsForZSet().add(logKey, String.valueOf(now), now);
            redisTemplate.expire(logKey, windowSeconds, TimeUnit.SECONDS);
            return true;
        }

        return false;
    }

    @Override
    public int getRemainingQuota(String key, int limit, int windowSeconds) {
        String logKey = "sliding_window:" + key;
        long now = System.currentTimeMillis();
        long windowStart = now - (windowSeconds * 1000L);

        // Remove old entries
        redisTemplate.opsForZSet().removeRangeByScore(logKey, 0, windowStart);

        // Count entries in current window
        Long count = redisTemplate.opsForZSet().count(logKey, windowStart, now);

        return Math.max(0, limit - (count != null ? count.intValue() : 0));
    }

    @Override
    public long getResetTimeSeconds(String key, int windowSeconds) {
        String logKey = "sliding_window:" + key;
        long now = System.currentTimeMillis();

        // Get oldest entry in window
        var oldest = redisTemplate.opsForZSet().range(logKey, 0, 0);

        if (oldest != null && !oldest.isEmpty()) {
            long oldestTimestamp = Long.parseLong(oldest.iterator().next());
            long resetTime = oldestTimestamp + (windowSeconds * 1000L);
            return Math.max(0, (resetTime - now) / 1000);
        }

        return 0;
    }
}
