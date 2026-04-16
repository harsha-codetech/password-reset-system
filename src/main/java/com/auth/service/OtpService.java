package com.auth.service;

import com.auth.model.OtpData;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    // ConcurrentHashMap ensures thread-safety when multiple users reset at once
    private final Map<String, OtpData> otpStorage = new ConcurrentHashMap<>();
    private final Random random = new Random();

    /**
     * Generates a 6-digit OTP and stores it for 5 minutes.
     */
    public String generateOtp(String email) {
        String otp = String.format("%06d", random.nextInt(1000000));
        OtpData data = new OtpData(otp, LocalDateTime.now().plusMinutes(5));
        otpStorage.put(email, data);
        return otp;
    }

    /**
     * Task 1 & 2: Verification Logic.
     * Validates the OTP and removes it from storage if successful (one-time use).
     */
    public boolean validateOtp(String email, String providedOtp) {
        OtpData storedData = otpStorage.get(email);

        // Fail if no OTP exists for this email
        if (storedData == null) {
            return false;
        }

        // Fail if OTP has expired
        if (storedData.isExpired()) {
            otpStorage.remove(email);
            return false;
        }

        // Check if the provided OTP matches the stored one
        boolean isValid = storedData.otp().equals(providedOtp);

        if (isValid) {
            otpStorage.remove(email); // Invalidate after successful use
        }

        return isValid;
    }
}