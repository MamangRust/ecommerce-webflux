package com.sanedge.ecommerce.service;

import com.sanedge.ecommerce.models.RefreshToken;
import com.sanedge.ecommerce.models.User;

import reactor.core.publisher.Mono;

public interface RefreshTokenService {
    Mono<RefreshToken> findByToken(String token);

    Mono<RefreshToken> createRefreshToken(Long userId);

    Mono<RefreshToken> verifyExpiration(RefreshToken token);

    Mono<RefreshToken> findyByUser(User user);

    Mono<Integer> deleteByUserId(Long userId);

    Mono<RefreshToken> updateExpiratyDate(RefreshToken refreshToken);
}