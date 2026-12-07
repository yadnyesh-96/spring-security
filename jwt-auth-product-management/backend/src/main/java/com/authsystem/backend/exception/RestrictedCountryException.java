package com.authsystem.backend.exception;

public class RestrictedCountryException extends RuntimeException {
    
    public RestrictedCountryException(String message){
        super(message);
    }
}
