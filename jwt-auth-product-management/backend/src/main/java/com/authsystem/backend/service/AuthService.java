package com.authsystem.backend.service;

import com.authsystem.backend.dto.LoginRequest;
import com.authsystem.backend.dto.LoginResponse;
import com.authsystem.backend.dto.LogoutResponse;
import com.authsystem.backend.dto.SignupRequest;
import com.authsystem.backend.dto.SignupResponse;
import com.authsystem.backend.dto.VerifyOtpRequest;
import com.authsystem.backend.dto.VerifyOtpResponse;
import com.authsystem.backend.enums.Role;
import com.authsystem.backend.exception.DuplicateUserException;
import com.authsystem.backend.exception.InvalidOtpException;
import com.authsystem.backend.model.User;
import com.authsystem.backend.repository.UserRepository;
import com.authsystem.backend.security.JwtService;
import com.authsystem.backend.security.TokenRevocationService;

import io.jsonwebtoken.Claims;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final OtpService otpService;
        private final CountryValidationService countryValidationService;
        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;
        private final TokenRevocationService tokenRevocationService;

        public AuthService(
                        UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        OtpService otpService,
                        CountryValidationService countryValidationService,
                        AuthenticationManager authenticationManager,
                        JwtService jwtService,
                        TokenRevocationService tokenRevocationService) {

                this.userRepository = userRepository;
                this.passwordEncoder = passwordEncoder;
                this.otpService = otpService;
                this.countryValidationService = countryValidationService;
                this.authenticationManager = authenticationManager;
                this.jwtService = jwtService;
                this.tokenRevocationService = tokenRevocationService;
        }

        public SignupResponse signup(
                        SignupRequest request,
                        String ipAddress) {

                if (request.role() != Role.STANDARD_USER) {

                        throw new IllegalArgumentException(
                                        "Public registration is allowed only for standard users");
                }

                String email = request.email()
                                .trim()
                                .toLowerCase(Locale.ROOT);

                if (userRepository.existsByEmail(email)) {

                        throw new DuplicateUserException(
                                        "Email is already registered");
                }

                // Validation user's country before registration.
                countryValidationService.validateCountry(ipAddress);

                String passwordHash = passwordEncoder.encode(request.password());

                User user = new User(
                                request.username(),
                                email,
                                passwordHash,
                                Role.STANDARD_USER);

                if (!userRepository.save(user)) {

                        throw new DuplicateUserException(
                                        "Email is already registered");
                }

                // Generate OTP after successful registration.
                String otp = otpService.generateOtp(email);

                // DEVELOPMENT ONLY: simulated OTP delivery.
                System.out.println("Generated OTP for " + email + ": " + otp);

                return new SignupResponse(
                                user.getId(),
                                user.getUsername(),
                                user.getEmail(),
                                user.getRole(),
                                user.isVerified(),
                                "Registration successful. OTP verification required.");
        }

        public VerifyOtpResponse verifyOtp(VerifyOtpRequest request) {

                String email = request.email()
                                .trim()
                                .toLowerCase(Locale.ROOT);

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new InvalidOtpException(
                                                "User not registered"));

                if (user.isVerified()) {

                        throw new InvalidOtpException(
                                        "User is already verified");
                }

                otpService.verifyOtp(email, request.otp());

                user.markAsVerified();

                return new VerifyOtpResponse(
                                email,
                                user.isVerified(),
                                "OTP verification successful");
        }

        // Login Method
        public LoginResponse login(LoginRequest request) {

                String email = request.email()
                                .trim()
                                .toLowerCase(Locale.ROOT);

                Authentication authentication = authenticationManager.authenticate(

                                new UsernamePasswordAuthenticationToken(
                                                email,
                                                request.password()));

                User user = userRepository
                                .findByEmail(authentication.getName())
                                .orElseThrow();

                String token = jwtService.generateToken(user);

                return new LoginResponse(

                                token,

                                "Bearer",

                                jwtService.getExpirationMs() / 100,

                                user.getUsername(),

                                user.getEmail(),

                                user.getRole(),

                                "Login successful");
        }

        public LogoutResponse logout(
                        String token,
                        String email) {

                Claims claims = jwtService.extractAllClaims(token);

                User user = userRepository.findByEmail(email)

                                .orElseThrow(() -> new BadCredentialsException(
                                                "Invalid user account"));

                if (!email.equals(claims.getSubject())
                                || !user.getId().toString().equals(
                                                claims.get("userId", String.class))) {

                        throw new BadCredentialsException(
                                        "Invalid JWT identity");
                }

                tokenRevocationService.revokeToken(

                                claims.getId(),

                                claims.getExpiration().toInstant());

                SecurityContextHolder.clearContext();

                return new LogoutResponse(
                                user.getUsername() + " Logged Out");
        }
}