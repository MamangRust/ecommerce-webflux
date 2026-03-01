package com.sanedge.ecommerce.repository.user;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.User;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface UserQueryRepository extends R2dbcRepository<User, Long> {
    @Query("""
                SELECT *
                FROM users
                WHERE deleted_at IS NULL
                  AND (:keyword IS NULL
                       OR LOWER(firstname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(lastname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(email) LIKE CONCAT('%', :keyword, '%'))
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<User> findAllUsers(@Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT *
                FROM users
                WHERE deleted_at NOT NULL
                  AND (:keyword IS NULL
                       OR LOWER(firstname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(lastname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(email) LIKE CONCAT('%', :keyword, '%'))
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<User> findActiveUsers(@Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT *
                FROM users
                WHERE deleted_at IS NOT NULL
                  AND (:keyword IS NULL
                       OR LOWER(firstname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(lastname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(email) LIKE CONCAT('%', :keyword, '%'))
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<User> findTrashedUsers(@Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*) FROM users
                WHERE deleted_at IS NULL
                  AND (:keyword IS NULL OR LOWER(firstname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(lastname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(email) LIKE CONCAT('%', :keyword, '%'))
            """)
    Mono<Long> countActiveUsers(@Param("keyword") String keyword);

    @Query("""
                SELECT COUNT(*) FROM users
                WHERE deleted_at IS NOT NULL
                  AND (:keyword IS NULL OR LOWER(firstname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(lastname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(email) LIKE CONCAT('%', :keyword, '%'))
            """)
    Mono<Long> countTrashedUsers(@Param("keyword") String keyword);

    @Query("""
                SELECT COUNT(*) FROM users
                WHERE (:keyword IS NULL OR LOWER(firstname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(lastname) LIKE CONCAT('%', :keyword, '%')
                       OR LOWER(email) LIKE CONCAT('%', :keyword, '%'))
            """)
    Mono<Long> countAllUsers(@Param("keyword") String keyword);

    Mono<User> findByUserId(Integer userId);

    Mono<User> findByEmail(String email);

    Mono<User> findByUsername(String username);
}
