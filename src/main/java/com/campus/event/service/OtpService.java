package com.campus.event.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    // Map of Email -> OtpData
    private final Map<String, OtpData> otpStorage = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public String generateAndStoreOtp(String email) {
        String otp = String.format("%06d", random.nextInt(1000000));
        // OTP valid for 5 minutes
        otpStorage.put(email, new OtpData(otp, LocalDateTime.now().plusMinutes(5)));
        System.out.println("========== DEVELOPMENT OTP LOG ==========");
        System.out.println("OTP for " + email + " is: " + otp);
        System.out.println("=========================================");
        return otp;
    }

    public boolean verifyOtp(String email, String otp) {
        OtpData otpData = otpStorage.get(email);
        if (otpData == null) {
            return false;
        }

        if (LocalDateTime.now().isAfter(otpData.expiryTime)) {
            otpStorage.remove(email); // Expired
            return false;
        }

        if (otpData.otp.equals(otp)) {
            otpStorage.remove(email); // Used successfully
            return true;
        }

        return false;
    }

    private static class OtpData {
        String otp;
        LocalDateTime expiryTime;

        OtpData(String otp, LocalDateTime expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }
    }
}
