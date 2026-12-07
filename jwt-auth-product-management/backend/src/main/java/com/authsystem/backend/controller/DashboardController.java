package com.authsystem.backend.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.authsystem.backend.model.User;
import com.authsystem.backend.repository.UserRepository;

@RestController 
@RequestMapping("/api")
public class DashboardController {
    
    private final UserRepository userRepository;

    public DashboardController(
            UserRepository userRepository){
        
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String,String>> dashboard(
            Authentication authentication){
        
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();
            
        return ResponseEntity.ok(
                Map.of(
                    "message",
                    "Welcome "+ user.getUsername()
                )
        );
    }
}
