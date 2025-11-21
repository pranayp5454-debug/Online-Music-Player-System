package com.example.music_player_backend.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.music_player_backend.dto.AuthRequest;
import com.example.music_player_backend.dto.RegisterRequest;
import com.example.music_player_backend.model.User;
import com.example.music_player_backend.repository.UserRepository;

@RestController
@RequestMapping("/api/auth")   // base path
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();

        if (request.getUsername() == null || request.getPassword() == null ||
                request.getUsername().isBlank() || request.getPassword().isBlank()) {
            response.put("success", false);
            response.put("message", "Username and password cannot be empty");
            return ResponseEntity.badRequest().body(response);
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            response.put("success", false);
            response.put("message", "Username already exists");
            return ResponseEntity.badRequest().body(response);
        }

        String role = request.getRole();
        if (role == null || role.isBlank()) {
            role = "USER";
        } else {
            role = role.toUpperCase();
            if (!role.equals("USER") && !role.equals("ADMIN")) {
                response.put("success", false);
                response.put("message", "Role must be USER or ADMIN");
                return ResponseEntity.badRequest().body(response);
            }
        }

        User user = new User(request.getUsername(), request.getPassword(), role);
        userRepository.save(user);

        response.put("success", true);
        response.put("message", "User registered successfully");
        response.put("role", role);
        return ResponseEntity.ok(response);
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        Map<String, Object> response = new HashMap<>();

        return userRepository.findByUsername(request.getUsername())
                .map(user -> {
                    if (!user.getPassword().equals(request.getPassword())) {
                        response.put("success", false);
                        response.put("message", "Invalid password");
                        return ResponseEntity.status(401).body(response);
                    }

                    String dbRole = user.getRole();
                    String requestedRole = request.getRole();

                    if (requestedRole != null && !requestedRole.isBlank()) {
                        requestedRole = requestedRole.toUpperCase();
                        if (!requestedRole.equals(dbRole)) {
                            response.put("success", false);
                            response.put("message",
                                    "Role mismatch: this account is registered as " + dbRole);
                            return ResponseEntity.status(403).body(response);
                        }
                    }

                    response.put("success", true);
                    response.put("message", "Login successful");
                    response.put("role", dbRole);
                    response.put("username", user.getUsername());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    response.put("success", false);
                    response.put("message", "User not found");
                    return ResponseEntity.status(404).body(response);
                });
    }
}
