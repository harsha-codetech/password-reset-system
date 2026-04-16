package com.auth.model;

import java.time.LocalDateTime;

/**
 * Task 1: Data model to hold OTP and its expiry logic.
 */
public record OtpData(String otp, LocalDateTime expiry) {
    
    /**
     * Checks if the current time has passed the stored expiry time.
     * @return true if the OTP is no longer valid.
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiry);
    }
}