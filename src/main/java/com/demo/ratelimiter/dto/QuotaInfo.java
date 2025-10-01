package com.demo.ratelimiter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuotaInfo {
    private String algorithm;
    private int limit;
    private int remaining;
    private long resetInSeconds;
    private String message;
}
