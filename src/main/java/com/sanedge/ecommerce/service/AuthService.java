package com.sanedge.ecommerce.service;

import com.sanedge.ecommerce.domain.requests.auth.AuthRequest;
import com.sanedge.ecommerce.domain.requests.auth.RegisterRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.auth.TokenResponse;
import com.sanedge.ecommerce.domain.responses.user.UserResponse;
import reactor.core.publisher.Mono;

public interface AuthService {
    Mono<ApiResponse<TokenResponse>> login(AuthRequest loginRequest);

    Mono<ApiResponse<UserResponse>> register(RegisterRequest registerRequest);

    Mono<ApiResponse<TokenResponse>> refreshToken(String refreshToken);

    Mono<ApiResponse<UserResponse>> getCurrentUser();
}