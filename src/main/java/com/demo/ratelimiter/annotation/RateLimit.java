package com.demo.ratelimiter.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to apply rate limiting to controller methods
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * Algorithm type to use
     */
    AlgorithmType algorithm();

    /**
     * Maximum number of requests allowed
     */
    int limit();

    /**
     * Time window in seconds
     */
    int windowSeconds();

    /**
     * Key prefix for rate limiting (default uses IP address)
     */
    String keyPrefix() default "";

    enum AlgorithmType {
        TOKEN_BUCKET,
        FIXED_WINDOW,
        SLIDING_WINDOW,
        LEAKY_BUCKET
    }
}
