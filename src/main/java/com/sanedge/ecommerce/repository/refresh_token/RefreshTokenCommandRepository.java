package com.sanedge.ecommerce.repository.refresh_token;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.RefreshToken;

import reactor.core.publisher.Mono;

@Repository
public interface RefreshTokenCommandRepository extends R2dbcRepository<RefreshToken, Long> {
        @Query("DELETE FROM refresh_tokens WHERE token = :token")
        Mono<Integer> deleteByToken(@Param("token") String token);

        @Query("DELETE FROM refresh_tokens WHERE user_id = :userId")
        Mono<Integer> deleteByUserId(@Param("userId") Long userId);
}
