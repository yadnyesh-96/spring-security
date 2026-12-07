package com.authsystem.backend.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.authsystem.backend.exception.InvalidOtpException;
import com.authsystem.backend.model.OtpDetails;

@Service
public class OtpService {

    private static final int OTP_LENGTH = 6;

    private static final int MAX_ATTEMPTS = 5;

    private static final Duration OTP_VALIDITY = Duration.ofMinutes(5);

    private final SecureRandom secureRandom = new SecureRandom();

    private final Map<String, OtpDetails> otpStorage = new ConcurrentHashMap<>();

    public String generateOtp(String email) {

        String normalizedEmail = normalizeEmail(email);

        StringBuilder otpBuilder = new StringBuilder();

        for (int i = 0; i < OTP_LENGTH; i++) {
            otpBuilder.append(secureRandom.nextInt(10));
        }

        String otp = otpBuilder.toString();

        OtpDetails otpDetails = new OtpDetails(
                otp,
                Instant.now().plus(OTP_VALIDITY));

        otpStorage.put(normalizedEmail, otpDetails);

        return otp;
    }

    public void verifyOtp(String email, String otp) {

        String normalizedEmail = normalizeEmail(email);

        String[] errorMessage = { null };

        otpStorage.compute(normalizedEmail, (key, details) -> {

            if (details == null) {

                errorMessage[0] = "OTP not found or already used";

                return null;
            }

            if (details.isExpired()) {

                errorMessage[0] = "OTP has expired";

                return null;
            }

            if (!details.getOtp().equals(otp)) {

                details.incrementFailedAttempts();

                if (details.getFailedAttempts() >= MAX_ATTEMPTS) {

                    errorMessage[0] = "Maximum OTP attempts exceeded";

                    return null;
                }

                int remainingAttempts = MAX_ATTEMPTS - details.getFailedAttempts();

                errorMessage[0] = "Invalid OTP. Remaining attempts: "
                        + remainingAttempts;

                return details;
            }

            // Correct OTP: remove it to prevent reuse.
            return null;
        });

        if (errorMessage[0] != null) {

            throw new InvalidOtpException(errorMessage[0]);
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
