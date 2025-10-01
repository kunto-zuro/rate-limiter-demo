package com.demo.ratelimiter.algorithm;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Fixed Window Algorithm
 * Count requests in fixed time windows. Simple but can have burst at window edges.
 */
@Component("fixedWindow")
public class FixedWindowRateLimiter implements RateLimiter {

    private final RedisTemplate<String, String> redisTemplate;

    public FixedWindowRateLimiter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean tryAcquire(String key, int limit, int windowSeconds) {
        long now = System.currentTimeMillis() / 1000; // current time in seconds
        long windowStart = (now / windowSeconds) * windowSeconds; // align to window boundary
        String windowKey = "fixed_window:" + key + ":" + windowStart;

        Long count = redisTemplate.opsForValue().increment(windowKey);

        if (count == 1) {
            // First request in this window, set expiration
            redisTemplate.expire(windowKey, windowSeconds, TimeUnit.SECONDS);
        }

        return count <= limit;
    }

    @Override
    public int getRemainingQuota(String key, int limit, int windowSeconds) {
        long now = System.currentTimeMillis() / 1000;
        long windowStart = (now / windowSeconds) * windowSeconds;
        String windowKey = "fixed_window:" + key + ":" + windowStart;

        String countStr = redisTemplate.opsForValue().get(windowKey);
        int count = countStr != null ? Integer.parseInt(countStr) : 0;

        return Math.max(0, limit - count);
    }

    @Override
    public long getResetTimeSeconds(String key, int windowSeconds) {
        long now = System.currentTimeMillis() / 1000;
        long windowStart = (now / windowSeconds) * windowSeconds;
        long windowEnd = windowStart + windowSeconds;
        return windowEnd - now;
    }
}
