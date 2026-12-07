package com.authsystem.backend.exception;

public class DuplicateUserException extends RuntimeException{
    
    public DuplicateUserException(String message){
        super(message);
    }
}
