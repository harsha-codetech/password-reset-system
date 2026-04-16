package com.auth;

import com.auth.service.OtpService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

@SpringBootApplication
@RestController
@RequestMapping("/api/auth")
public class PasswordResetApp {

    @Autowired
    private OtpService otpService;

    public static void main(String[] args) {
        SpringApplication.run(PasswordResetApp.class, args);
    }

    /**
     * Step 1: User requests a reset.
     * Generates an OTP and (theoretically) sends it to their email.
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        if (email == null || email.isEmpty()) {
            return ResponseEntity.badRequest().body("Email is required");
        }
        
        String otp = otpService.generateOtp(email);
        
        // In production, you'd call an EmailService here.
        // For this task, we return it in the response for easy testing.
        return ResponseEntity.ok("OTP sent to your email. (Debug OTP: " + otp + ")");
    }

    /**
     * Step 2: User submits the OTP and their new password.
     */
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        boolean isValid = otpService.validateOtp(email, otp);

        if (isValid) {
            // Here you would call your UserRepository to update the password
            return ResponseEntity.ok("Password has been reset successfully.");
        } else {
            return ResponseEntity.status(401).body("Invalid or expired OTP.");
        }
    }
}