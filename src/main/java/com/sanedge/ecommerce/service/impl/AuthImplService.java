package com.sanedge.ecommerce.service.impl;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.auth.AuthRequest;
import com.sanedge.ecommerce.domain.requests.auth.RegisterRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.auth.TokenResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponse;
import com.sanedge.ecommerce.models.RefreshToken;
import com.sanedge.ecommerce.models.User;
import com.sanedge.ecommerce.repository.refresh_token.RefreshTokenCommandRepository;
import com.sanedge.ecommerce.repository.refresh_token.RefreshTokenQueryRepository;
import com.sanedge.ecommerce.repository.role.RoleQueryRepository;
import com.sanedge.ecommerce.repository.user.UserCommandRepository;
import com.sanedge.ecommerce.repository.user.UserQueryRepository;
import com.sanedge.ecommerce.security.JwtProvider;
import com.sanedge.ecommerce.security.UserDetailsImpl;
import com.sanedge.ecommerce.service.AuthService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthImplService implements AuthService {

    private final ReactiveAuthenticationManager authenticationManager;
    private final UserQueryRepository userQueryRepository;
    private final UserCommandRepository userCommandRepository;
    private final JwtProvider jwtProvider;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenQueryRepository refreshTokenQueryRepository;
    private final RefreshTokenCommandRepository refreshTokenCommandRepository;
    private final RoleQueryRepository roleQueryRepository;

   @Override
public Mono<ApiResponse<TokenResponse>> login(AuthRequest loginRequest) {
    return authenticationManager
            .authenticate(new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()))
            .flatMap(authentication -> {
                UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

                return userQueryRepository.findByUsername(userDetails.getUsername())
                        .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                        .flatMap(user -> {
                            String accessToken = jwtProvider.generateAccessToken(user.getUsername());
                            String refreshTokenStr = jwtProvider.generateRefreshToken(user.getUsername());
                            LocalDateTime expiration = LocalDateTime.now()
                                        .plusSeconds(jwtProvider.getJwtRefreshExpirationMs() / 1000);

                            return refreshTokenQueryRepository.findByUserId(user.getUserId())
                                    .flatMap(existing -> {
                                        existing.setToken(refreshTokenStr);
                                        existing.setExpiration(expiration);
                                        return refreshTokenCommandRepository.save(existing);
                                    })
                                    .switchIfEmpty(Mono.defer(() -> {
                                        RefreshToken newToken = new RefreshToken();
                                        newToken.setUserId(user.getUserId());
                                        newToken.setToken(refreshTokenStr);
                                        newToken.setExpiration(expiration);
                                        return refreshTokenCommandRepository.save(newToken);
                                    }))
                                    .map(savedToken -> {
                                        TokenResponse tokenResponse = TokenResponse.builder()
                                                .access_token(accessToken)
                                                .refresh_token(savedToken.getToken())
                                                .build();
                                        return ApiResponse.<TokenResponse>builder()
                                                .status("success")
                                                .message("Login successful")
                                                .data(tokenResponse)
                                                .build();
                                    });
                        });
            })
            .onErrorResume(e -> {
                log.error("💥 Login failed for user {}", loginRequest.getUsername(), e);
                String message = e.getMessage().equals("User not found")
                        ? "User not found"
                        : "Login failed";
                return Mono.just(ApiResponse.<TokenResponse>builder()
                        .status("error")
                        .message(message)
                        .data(null)
                        .build());
            });
}

    @Override
    public Mono<ApiResponse<UserResponse>> register(RegisterRequest registerRequest) {
        return userQueryRepository.findByEmail(registerRequest.getEmail())
                .flatMap(existingUser -> Mono.just(ApiResponse.<UserResponse>builder()
                        .status("error")
                        .message("Email already registered")
                        .data(null)
                        .build()))
                .switchIfEmpty(
                        roleQueryRepository.findByRoleName("ROLE_ADMIN")
                                .switchIfEmpty(Mono.error(new RuntimeException("Default role not found")))
                                .flatMap(role -> {
                                    User newUser = new User();
                                    newUser.setUsername(registerRequest.getUsername());
                                    newUser.setFirstname(registerRequest.getFirstname());
                                    newUser.setLastname(registerRequest.getLastname());
                                    newUser.setEmail(registerRequest.getEmail());
                                    newUser.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
                                    newUser.setRoles(Set.of(role));
                                    return userCommandRepository.save(newUser);
                                })
                                .map(savedUser -> ApiResponse.<UserResponse>builder()
                                        .status("success")
                                        .message("User registered successfully")
                                        .data(UserResponse.from(savedUser))
                                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to register user {}", registerRequest.getEmail(), e);
                    return Mono.just(ApiResponse.<UserResponse>builder()
                            .status("error")
                            .message(e.getMessage() != null ? e.getMessage() : "Failed to register user")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<TokenResponse>> refreshToken(String refreshToken) {
        return refreshTokenQueryRepository.findByToken(refreshToken)
                .switchIfEmpty(Mono.error(new RuntimeException("Refresh token not found")))
                .flatMap(storedToken -> {
                    if (storedToken.getExpiration().isBefore(LocalDateTime.now())) {
                        return Mono.error(new RuntimeException("Refresh token expired"));
                    }

                    return userQueryRepository.findById(storedToken.getUserId())
                            .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                            .flatMap(user -> {
                                String newAccessToken = jwtProvider.generateAccessToken(user.getUsername());

                                storedToken.setExpiration(LocalDateTime.now()
                                        .plusSeconds(jwtProvider.getJwtRefreshExpirationMs() / 1000));

                                return refreshTokenCommandRepository.save(storedToken)
                                        .map(saved -> ApiResponse.<TokenResponse>builder()
                                                .status("success")
                                                .message("Access token refreshed successfully")
                                                .data(TokenResponse.builder()
                                                        .access_token(newAccessToken)
                                                        .refresh_token(refreshToken)
                                                        .build())
                                                .build());
                            });
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to refresh token {}", refreshToken, e);
                    return Mono.just(ApiResponse.<TokenResponse>builder()
                            .status("error")
                            .message(e.getMessage() != null ? e.getMessage() : "Failed to refresh token")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<UserResponse>> getCurrentUser() {
        return ReactiveSecurityContextHolder.getContext()
                .map(ctx -> ctx.getAuthentication().getName())
                .flatMap(username -> userQueryRepository.findByUsername(username)
                        .switchIfEmpty(Mono.error(new RuntimeException("User not found")))
                        .map(user -> ApiResponse.<UserResponse>builder()
                                .status("success")
                                .message("Current user fetched successfully")
                                .data(UserResponse.from(user))
                                .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch current user", e);
                    return Mono.just(ApiResponse.<UserResponse>builder()
                            .status("error")
                            .message(e.getMessage() != null ? e.getMessage() : "Failed to fetch current user")
                            .data(null)
                            .build());
                });
    }
}