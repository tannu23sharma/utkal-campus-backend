package com.utkalcampus.backend.controller;

import com.utkalcampus.backend.dto.AuthResponse;
import com.utkalcampus.backend.dto.LoginRequest;
import com.utkalcampus.backend.dto.RegisterRequest;
import com.utkalcampus.backend.entity.Role;
import com.utkalcampus.backend.entity.User;
import com.utkalcampus.backend.repository.UserRepository;
import com.utkalcampus.backend.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();

        // Optional campus lock: uncomment when ready to enforce Utkal emails
        // if (!normalizedEmail.endsWith("@utkaluniversity.ac.in")) {
        //     return ResponseEntity.badRequest().body(Map.of("error", "Use your @utkaluniversity.ac.in email"));
        // }

        if (userRepository.existsByEmail(normalizedEmail)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Email is already registered"));
        }

        User user = User.builder()
                .fullName(req.fullName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(req.password()))
                .department(req.department())
                .semester(req.semester())
                .role(Role.STUDENT)
                .build();

        userRepository.save(user);
        String token = jwtService.generateToken(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, user.getEmail(), user.getFullName(), user.getRole().name()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        String normalizedEmail = req.email().trim().toLowerCase();

        return userRepository.findByEmail(normalizedEmail)
                .filter(user -> passwordEncoder.matches(req.password(), user.getPassword()))
                .<ResponseEntity<?>>map(user -> {
                    String token = jwtService.generateToken(user);
                    return ResponseEntity.ok(
                            new AuthResponse(token, user.getEmail(), user.getFullName(), user.getRole().name())
                    );
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid email or password")));
    }
}

