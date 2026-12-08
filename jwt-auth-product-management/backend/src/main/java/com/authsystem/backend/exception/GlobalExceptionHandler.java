package com.authsystem.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.jsonwebtoken.JwtException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(DuplicateUserException.class)
        public ResponseEntity<Map<String, String>> handleDuplicateUser(
                        DuplicateUserException ex) {

                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(Map.of("message", ex.getMessage()));
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidationException(
                        MethodArgumentNotValidException ex) {

                Map<String, String> errors = new LinkedHashMap<>();

                ex.getBindingResult()
                                .getFieldErrors()
                                .forEach(error -> errors.merge(
                                                error.getField(),
                                                error.getDefaultMessage(),
                                                (first, second) -> first + "; " + second));

                Map<String, Object> response = new LinkedHashMap<>();

                response.put("message", "Validation failed");
                response.put("errors", errors);

                return ResponseEntity.badRequest().body(response);
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<Map<String, String>> handleInvalidRequest(
                        HttpMessageNotReadableException ex) {

                return ResponseEntity.badRequest().body(
                                Map.of(
                                                "message",
                                                "Invalid request body or unsupported field value"));
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<Map<String, String>> handleIllegalArgument(
                        IllegalArgumentException ex) {

                return ResponseEntity.badRequest().body(
                                Map.of(
                                                "message",
                                                ex.getMessage() != null
                                                                ? ex.getMessage()
                                                                : "Invalid request"));
        }

        @ExceptionHandler(InvalidOtpException.class)
        public ResponseEntity<Map<String, String>> handleInvalidOtp(
                        InvalidOtpException ex) {

                return ResponseEntity
                                .badRequest()
                                .body(Map.of("message", ex.getMessage()));
        }

        @ExceptionHandler(CountryDetectionException.class)
        public ResponseEntity<Map<String, String>> handleCountryDetection(CountryDetectionException ex) {

                return ResponseEntity
                                .status(HttpStatus.SERVICE_UNAVAILABLE)
                                .body(Map.of("message", ex.getMessage()));
        }

        @ExceptionHandler(RestrictedCountryException.class)
        public ResponseEntity<Map<String, String>> handleRestrictedCountry(RestrictedCountryException ex) {

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(Map.of("message", ex.getMessage()));
        }

        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<Map<String, String>> handleAuthenticationException(
                        AuthenticationException ex) {

                return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of(
                                                "message", "Login Failed",
                                                "errorUrl", "/api/error"));
        }

        @ExceptionHandler(JwtException.class)
        public ResponseEntity<Map<String, String>> handleJwtException(JwtException ex) {

                return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of(
                                                "message",
                                                "Invalid or expired JWT"));
        }

        @ExceptionHandler(ProductNotFoundException.class)
        public ResponseEntity<Map<String, String>> handleProductNotFound(
                        ProductNotFoundException ex) {

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(Map.of(
                                                "message",
                                                ex.getMessage()));
        }

}