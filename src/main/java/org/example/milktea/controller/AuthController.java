package org.example.milktea.controller;

import jakarta.validation.Valid;

import org.example.milktea.dto.LoginRequest;
import org.example.milktea.dto.RegisterRequest;
import org.example.milktea.dto.TokenResponse;
import org.example.milktea.entity.User;
import org.example.milktea.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;


    public AuthController(
            AuthService authService
    ) {
        this.authService = authService;
    }


    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid
            @RequestBody
            RegisterRequest request
    ) {

        User user =
                authService.register(
                        request
                );


        return ResponseEntity
                .status(
                        HttpStatus.CREATED
                )
                .body(
                        new RegisterResult(
                                user.getId(),
                                user.getPhone(),
                                user.getEmail(),
                                user.getRole()
                        )
                );
    }


    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(
            @Valid
            @RequestBody
            LoginRequest request
    ) {

        return ResponseEntity.ok(
                authService.login(
                        request
                )
        );
    }


    public record RegisterResult(
            Long id,
            String phone,
            String email,
            String role
    ) {
    }
}
