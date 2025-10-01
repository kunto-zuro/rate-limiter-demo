package com.demo.ratelimiter.algorithm;

/**
 * Interface for all rate limiting algorithms
 */
public interface RateLimiter {

    /**
     * Try to acquire permission for a request
     *
     * @param key Unique identifier (e.g., user ID, IP address)
     * @param limit Maximum number of requests allowed
     * @param windowSeconds Time window in seconds
     * @return true if request is allowed, false if rate limit exceeded
     */
    boolean tryAcquire(String key, int limit, int windowSeconds);

    /**
     * Get remaining quota for the key
     *
     * @param key Unique identifier
     * @param limit Maximum number of requests allowed
     * @param windowSeconds Time window in seconds
     * @return remaining number of requests
     */
    int getRemainingQuota(String key, int limit, int windowSeconds);

    /**
     * Get time in seconds until the rate limit resets
     *
     * @param key Unique identifier
     * @param windowSeconds Time window in seconds
     * @return seconds until reset
     */
    long getResetTimeSeconds(String key, int windowSeconds);
}
