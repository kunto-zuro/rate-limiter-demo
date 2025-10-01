package com.demo.ratelimiter.algorithm;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Token Bucket Algorithm
 * Tokens are added to bucket at fixed rate. Request consumes 1 token.
 * Allows burst of traffic as long as tokens available.
 */
@Component("tokenBucket")
public class TokenBucketRateLimiter implements RateLimiter {

    private final RedisTemplate<String, String> redisTemplate;

    public TokenBucketRateLimiter(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean tryAcquire(String key, int limit, int windowSeconds) {
        String tokenKey = "token_bucket:" + key;
        String lastRefillKey = "token_bucket_refill:" + key;

        long now = System.currentTimeMillis();
        String lastRefillStr = redisTemplate.opsForValue().get(lastRefillKey);
        long lastRefill = lastRefillStr != null ? Long.parseLong(lastRefillStr) : now;

        // Calculate tokens to add based on time passed
        double tokensToAdd = ((now - lastRefill) / 1000.0) * (limit / (double) windowSeconds);

        String currentTokensStr = redisTemplate.opsForValue().get(tokenKey);
        double currentTokens = currentTokensStr != null ? Double.parseDouble(currentTokensStr) : limit;

        // Refill bucket
        currentTokens = Math.min(limit, currentTokens + tokensToAdd);

        // Try to consume 1 token
        if (currentTokens >= 1) {
            currentTokens -= 1;
            redisTemplate.opsForValue().set(tokenKey, String.valueOf(currentTokens), windowSeconds, TimeUnit.SECONDS);
            redisTemplate.opsForValue().set(lastRefillKey, String.valueOf(now), windowSeconds, TimeUnit.SECONDS);
            return true;
        }

        // Update current tokens even if request is rejected
        redisTemplate.opsForValue().set(tokenKey, String.valueOf(currentTokens), windowSeconds, TimeUnit.SECONDS);
        redisTemplate.opsForValue().set(lastRefillKey, String.valueOf(now), windowSeconds, TimeUnit.SECONDS);
        return false;
    }

    @Override
    public int getRemainingQuota(String key, int limit, int windowSeconds) {
        String tokenKey = "token_bucket:" + key;
        String lastRefillKey = "token_bucket_refill:" + key;

        long now = System.currentTimeMillis();
        String lastRefillStr = redisTemplate.opsForValue().get(lastRefillKey);
        long lastRefill = lastRefillStr != null ? Long.parseLong(lastRefillStr) : now;

        double tokensToAdd = ((now - lastRefill) / 1000.0) * (limit / (double) windowSeconds);

        String currentTokensStr = redisTemplate.opsForValue().get(tokenKey);
        double currentTokens = currentTokensStr != null ? Double.parseDouble(currentTokensStr) : limit;

        currentTokens = Math.min(limit, currentTokens + tokensToAdd);

        return (int) Math.floor(currentTokens);
    }

    @Override
    public long getResetTimeSeconds(String key, int windowSeconds) {
        Long ttl = redisTemplate.getExpire("token_bucket:" + key, TimeUnit.SECONDS);
        return ttl != null && ttl > 0 ? ttl : 0;
    }
}
