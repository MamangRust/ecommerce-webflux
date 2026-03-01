package com.sanedge.ecommerce.repository.role;


import com.sanedge.ecommerce.models.Role;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface RoleQueryRepository extends R2dbcRepository<Role, Long> {
    @Query(value = """
            SELECT *
            FROM roles
            WHERE (:keyword IS NULL
                OR LOWER(role_name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY created_at ASC
            LIMIT :limit OFFSET :offset
            """)
    Flux<Role> findRoles(@Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query(value = """
            SELECT COUNT(*)
            FROM roles
            WHERE (:keyword IS NULL
                OR LOWER(role_name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Mono<Long> countRoles(@Param("keyword") String keyword);

    @Query(value = """
            SELECT *
            FROM roles
            WHERE deleted_at IS NULL
              AND (:keyword IS NULL
                OR LOWER(role_name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY created_at ASC
            LIMIT :limit OFFSET :offset
            """)
    Flux<Role> findActiveRoles(@Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query(value = """
            SELECT COUNT(*)
            FROM roles
            WHERE deleted_at IS NULL
              AND (:keyword IS NULL
                OR LOWER(role_name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Mono<Long> countActiveRoles(@Param("keyword") String keyword);

    @Query(value = """
            SELECT *
            FROM roles
            WHERE deleted_at IS NOT NULL
              AND (:keyword IS NULL
                OR LOWER(role_name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY deleted_at DESC
            LIMIT :limit OFFSET :offset
            """)
    Flux<Role> findTrashedRoles(@Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query(value = """
            SELECT COUNT(*)
            FROM roles
            WHERE deleted_at IS NOT NULL
              AND (:keyword IS NULL
                OR LOWER(role_name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Mono<Long> countTrashedRoles(@Param("keyword") String keyword);

    Mono<Role> findByRoleName(String roleName);

    @Query(value = """
            SELECT r.*
            FROM roles r
            JOIN user_roles ur ON ur.role_id = r.role_id
            WHERE ur.user_id = :userId
            ORDER BY r.created_at ASC
            """)
    Flux<Role> findUserRoles(@Param("userId") Long userId);
}