package com.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OtpServiceTest {

    private OtpService otpService;
    private final String TEST_EMAIL = "developer@example.com";

    @BeforeEach
    void setUp() {
        otpService = new OtpService();
    }

    @Test
    @DisplayName("Should successfully validate a correct OTP")
    void testValidOtp() {
        String generatedOtp = otpService.generateOtp(TEST_EMAIL);
        boolean isValid = otpService.validateOtp(TEST_EMAIL, generatedOtp);
        assertTrue(isValid, "The correct OTP should be validated successfully.");
    }

    @Test
    @DisplayName("Task 2: Should fail when an incorrect OTP is provided")
    void testInvalidOtp() {
        otpService.generateOtp(TEST_EMAIL);
        boolean isValid = otpService.validateOtp(TEST_EMAIL, "000000"); // Intentionally wrong
        assertFalse(isValid, "Reset attempt should fail with an incorrect OTP.");
    }

    @Test
    @DisplayName("Task 2: Should fail for an email that never requested a reset")
    void testNonExistentEmail() {
        boolean isValid = otpService.validateOtp("nonexistent@example.com", "123456");
        assertFalse(isValid, "Reset should fail if no OTP was ever generated for the email.");
    }

    @Test
    @DisplayName("Should invalidate OTP after a single successful use")
    void testOtpOneTimeUse() {
        String generatedOtp = otpService.generateOtp(TEST_EMAIL);
        
        // First attempt (Should succeed)
        otpService.validateOtp(TEST_EMAIL, generatedOtp);
        
        // Second attempt with same OTP (Should fail)
        boolean isSecondValid = otpService.validateOtp(TEST_EMAIL, generatedOtp);
        assertFalse(isSecondValid, "OTP should not be reusable after a successful reset.");
    }
}