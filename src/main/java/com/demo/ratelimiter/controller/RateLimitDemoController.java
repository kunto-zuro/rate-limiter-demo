package com.demo.ratelimiter.controller;

import com.demo.ratelimiter.algorithm.RateLimiter;
import com.demo.ratelimiter.annotation.RateLimit;
import com.demo.ratelimiter.dto.ApiResponse;
import com.demo.ratelimiter.dto.QuotaInfo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
public class RateLimitDemoController {

    private final Map<String, RateLimiter> rateLimiters;

    @Autowired
    public RateLimitDemoController(Map<String, RateLimiter> rateLimiters) {
        this.rateLimiters = rateLimiters;
    }

    // Token Bucket - 10 requests per 60 seconds
    @GetMapping("/token-bucket")
    @RateLimit(algorithm = RateLimit.AlgorithmType.TOKEN_BUCKET, limit = 10, windowSeconds = 60, keyPrefix = "token-bucket")
    public ApiResponse tokenBucketTest() {
        return ApiResponse.success("Token Bucket: Request successful!",
            Map.of("algorithm", "Token Bucket", "description", "Allows burst traffic"));
    }

    // Fixed Window - 5 requests per 30 seconds
    @GetMapping("/fixed-window")
    @RateLimit(algorithm = RateLimit.AlgorithmType.FIXED_WINDOW, limit = 5, windowSeconds = 30, keyPrefix = "fixed-window")
    public ApiResponse fixedWindowTest() {
        return ApiResponse.success("Fixed Window: Request successful!",
            Map.of("algorithm", "Fixed Window", "description", "Simple but can have burst at edges"));
    }

    // Sliding Window - 8 requests per 60 seconds
    @GetMapping("/sliding-window")
    @RateLimit(algorithm = RateLimit.AlgorithmType.SLIDING_WINDOW, limit = 8, windowSeconds = 60, keyPrefix = "sliding-window")
    public ApiResponse slidingWindowTest() {
        return ApiResponse.success("Sliding Window: Request successful!",
            Map.of("algorithm", "Sliding Window", "description", "More accurate than fixed window"));
    }

    // Leaky Bucket - 6 requests per 45 seconds
    @GetMapping("/leaky-bucket")
    @RateLimit(algorithm = RateLimit.AlgorithmType.LEAKY_BUCKET, limit = 6, windowSeconds = 45, keyPrefix = "leaky-bucket")
    public ApiResponse leakyBucketTest() {
        return ApiResponse.success("Leaky Bucket: Request successful!",
            Map.of("algorithm", "Leaky Bucket", "description", "Smooths out traffic bursts"));
    }

    // Get quota info for each algorithm
    @GetMapping("/quota/{algorithm}")
    public QuotaInfo getQuota(@PathVariable String algorithm, HttpServletRequest request) {
        String clientId = getClientId(request);

        return switch (algorithm.toLowerCase()) {
            case "token-bucket" -> getQuotaInfo("token-bucket", clientId, "tokenBucket", 10, 60, "Token Bucket");
            case "fixed-window" -> getQuotaInfo("fixed-window", clientId, "fixedWindow", 5, 30, "Fixed Window");
            case "sliding-window" -> getQuotaInfo("sliding-window", clientId, "slidingWindow", 8, 60, "Sliding Window");
            case "leaky-bucket" -> getQuotaInfo("leaky-bucket", clientId, "leakyBucket", 6, 45, "Leaky Bucket");
            default -> new QuotaInfo("unknown", 0, 0, 0, "Unknown algorithm");
        };
    }

    private QuotaInfo getQuotaInfo(String prefix, String clientId, String limiterBean, int limit, int windowSeconds, String algorithmName) {
        String key = prefix + ":" + clientId;
        RateLimiter rateLimiter = rateLimiters.get(limiterBean);

        int remaining = rateLimiter.getRemainingQuota(key, limit, windowSeconds);
        long resetSeconds = rateLimiter.getResetTimeSeconds(key, windowSeconds);

        return new QuotaInfo(
            algorithmName,
            limit,
            remaining,
            resetSeconds,
            String.format("%d/%d requests remaining", remaining, limit)
        );
    }

    private String getClientId(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
