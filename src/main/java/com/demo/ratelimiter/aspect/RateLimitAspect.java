package com.demo.ratelimiter.aspect;

import com.demo.ratelimiter.algorithm.RateLimiter;
import com.demo.ratelimiter.annotation.RateLimit;
import com.demo.ratelimiter.exception.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;

@Slf4j
@Aspect
@Component
public class RateLimitAspect {

    private final Map<String, RateLimiter> rateLimiters;

    @Autowired
    public RateLimitAspect(Map<String, RateLimiter> rateLimiters) {
        this.rateLimiters = rateLimiters;
    }

    @Around("@annotation(com.demo.ratelimiter.annotation.RateLimit)")
    public Object rateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        RateLimit rateLimit = signature.getMethod().getAnnotation(RateLimit.class);

        // Get client identifier (IP address)
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String clientId = getClientId(request);
        String key = rateLimit.keyPrefix().isEmpty() ? clientId : rateLimit.keyPrefix() + ":" + clientId;

        // Select rate limiter based on algorithm
        RateLimiter rateLimiter = getRateLimiter(rateLimit.algorithm());

        // Try to acquire
        boolean allowed = rateLimiter.tryAcquire(key, rateLimit.limit(), rateLimit.windowSeconds());

        log.info("Rate limit check - Algorithm: {}, Key: {}, Allowed: {}",
                rateLimit.algorithm(), key, allowed);

        if (!allowed) {
            long retryAfter = rateLimiter.getResetTimeSeconds(key, rateLimit.windowSeconds());
            int remaining = rateLimiter.getRemainingQuota(key, rateLimit.limit(), rateLimit.windowSeconds());

            log.warn("Rate limit exceeded - Algorithm: {}, Key: {}, Retry after: {}s",
                    rateLimit.algorithm(), key, retryAfter);

            throw new RateLimitExceededException(
                    "Rate limit exceeded. Try again later.",
                    retryAfter,
                    remaining
            );
        }

        return joinPoint.proceed();
    }

    private String getClientId(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private RateLimiter getRateLimiter(RateLimit.AlgorithmType algorithm) {
        return switch (algorithm) {
            case TOKEN_BUCKET -> rateLimiters.get("tokenBucket");
            case FIXED_WINDOW -> rateLimiters.get("fixedWindow");
            case SLIDING_WINDOW -> rateLimiters.get("slidingWindow");
            case LEAKY_BUCKET -> rateLimiters.get("leakyBucket");
        };
    }
}
