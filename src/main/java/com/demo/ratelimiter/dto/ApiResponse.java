package com.demo.ratelimiter.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse {
    private boolean success;
    private String message;
    private Object data;
    private long timestamp;

    public static ApiResponse success(String message, Object data) {
        return new ApiResponse(true, message, data, System.currentTimeMillis());
    }

    public static ApiResponse error(String message) {
        return new ApiResponse(false, message, null, System.currentTimeMillis());
    }
}
