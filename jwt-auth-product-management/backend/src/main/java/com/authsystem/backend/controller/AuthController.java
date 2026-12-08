package com.authsystem.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.authsystem.backend.dto.LoginRequest;
import com.authsystem.backend.dto.LoginResponse;
import com.authsystem.backend.dto.LogoutResponse;
import com.authsystem.backend.dto.SignupRequest;
import com.authsystem.backend.dto.SignupResponse;
import com.authsystem.backend.dto.VerifyOtpRequest;
import com.authsystem.backend.dto.VerifyOtpResponse;
import com.authsystem.backend.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {

        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(
            @Valid @RequestBody SignupRequest request,
            HttpServletRequest httpRequest) {

        String ipAddress = httpRequest.getRemoteAddr();

        SignupResponse response = authService.signup(request, ipAddress);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<VerifyOtpResponse> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request) {

        VerifyOtpResponse response = authService.verifyOtp(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout(

            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,

            Authentication authentication) {

        String token = authorizationHeader.substring(7);

        LogoutResponse response = authService.logout(
                token,
                authentication.getName());

        return ResponseEntity.ok(response);
    }
}
