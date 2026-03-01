package com.sanedge.ecommerce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.auth.AuthRequest;
import com.sanedge.ecommerce.domain.requests.auth.RegisterRequest;
import com.sanedge.ecommerce.domain.requests.refresh_token.RefreshTokenRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.auth.TokenResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponse;
import com.sanedge.ecommerce.service.AuthService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> register(@RequestBody RegisterRequest req) {
        return authService.register(req)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> login(@RequestBody AuthRequest req) {
        return authService.login(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/healthchecker")
    public Mono<ResponseEntity<String>> healthChecker() {
        return Mono.just(ResponseEntity.ok("✅ API is up and running!"));
    }

    @GetMapping("/me")
    public Mono<ResponseEntity<ApiResponse<UserResponse>>> getMe() {
        return authService.getCurrentUser()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/refresh-token")
    public Mono<ResponseEntity<ApiResponse<TokenResponse>>> refreshToken(@RequestBody RefreshTokenRequest req) {
        return authService.refreshToken(req.getRefreshToken())
                .map(ResponseEntity::ok);
    }
}