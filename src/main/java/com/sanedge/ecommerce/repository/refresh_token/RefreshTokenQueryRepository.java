package com.sanedge.ecommerce.repository.refresh_token;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.RefreshToken;

import reactor.core.publisher.Mono;

@Repository
public interface RefreshTokenQueryRepository extends R2dbcRepository<RefreshToken, Long> {
    @Query(value = """
            SELECT *
            FROM refresh_tokens
            WHERE user_id = :userId AND deleted_at IS NULL
            ORDER BY created_at DESC
            LIMIT 1
            """)
    Mono<RefreshToken> findByUserId(@Param("userId") Long userId);

    @Query(value = """
            SELECT *
            FROM refresh_tokens
            WHERE token = :token AND deleted_at IS NULL
            """)
    Mono<RefreshToken> findByToken(@Param("token") String token);
}
