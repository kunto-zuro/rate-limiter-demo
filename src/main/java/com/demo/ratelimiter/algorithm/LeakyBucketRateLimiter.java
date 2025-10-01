package com.demo.ratelimiter.algorithm;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Leaky Bucket Algorithm
 * Requests leak out at constant rate. Smooths out bursts.
 * Queue fills up with incoming requests, processes at fixed rate.
 */
@Component("leakyBucket")
public class LeakyBucketRateLimiter implements RateLimiter {

    private final RedisTemplate<String, String> redisTemplate;

    public LeakyBucketRateLimiter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean tryAcquire(String key, int limit, int windowSeconds) {
        String bucketKey = "leaky_bucket:" + key;
        String lastLeakKey = "leaky_bucket_leak:" + key;

        long now = System.currentTimeMillis();
        String lastLeakStr = redisTemplate.opsForValue().get(lastLeakKey);
        long lastLeak = lastLeakStr != null ? Long.parseLong(lastLeakStr) : now;

        // Calculate how much has leaked since last check
        double leakRate = limit / (double) windowSeconds; // requests per second
        double leaked = ((now - lastLeak) / 1000.0) * leakRate;

        String currentLevelStr = redisTemplate.opsForValue().get(bucketKey);
        double currentLevel = currentLevelStr != null ? Double.parseDouble(currentLevelStr) : 0;

        // Apply leak
        currentLevel = Math.max(0, currentLevel - leaked);

        // Try to add new request
        if (currentLevel < limit) {
            currentLevel += 1;
            redisTemplate.opsForValue().set(bucketKey, String.valueOf(currentLevel), windowSeconds * 2, TimeUnit.SECONDS);
            redisTemplate.opsForValue().set(lastLeakKey, String.valueOf(now), windowSeconds * 2, TimeUnit.SECONDS);
            return true;
        }

        // Update even if rejected
        redisTemplate.opsForValue().set(bucketKey, String.valueOf(currentLevel), windowSeconds * 2, TimeUnit.SECONDS);
        redisTemplate.opsForValue().set(lastLeakKey, String.valueOf(now), windowSeconds * 2, TimeUnit.SECONDS);
        return false;
    }

    @Override
    public int getRemainingQuota(String key, int limit, int windowSeconds) {
        String bucketKey = "leaky_bucket:" + key;
        String lastLeakKey = "leaky_bucket_leak:" + key;

        long now = System.currentTimeMillis();
        String lastLeakStr = redisTemplate.opsForValue().get(lastLeakKey);
        long lastLeak = lastLeakStr != null ? Long.parseLong(lastLeakStr) : now;

        double leakRate = limit / (double) windowSeconds;
        double leaked = ((now - lastLeak) / 1000.0) * leakRate;

        String currentLevelStr = redisTemplate.opsForValue().get(bucketKey);
        double currentLevel = currentLevelStr != null ? Double.parseDouble(currentLevelStr) : 0;

        currentLevel = Math.max(0, currentLevel - leaked);

        return Math.max(0, limit - (int) Math.ceil(currentLevel));
    }

    @Override
    public long getResetTimeSeconds(String key, int windowSeconds) {
        String bucketKey = "leaky_bucket:" + key;

        String currentLevelStr = redisTemplate.opsForValue().get(bucketKey);
        double currentLevel = currentLevelStr != null ? Double.parseDouble(currentLevelStr) : 0;

        if (currentLevel > 0) {
            // Calculate when bucket will be empty based on window time
            // Simplified: return the window time as reset period
            Long ttl = redisTemplate.getExpire(bucketKey, java.util.concurrent.TimeUnit.SECONDS);
            return ttl != null && ttl > 0 ? ttl : windowSeconds;
        }

        return 0;
    }
}
