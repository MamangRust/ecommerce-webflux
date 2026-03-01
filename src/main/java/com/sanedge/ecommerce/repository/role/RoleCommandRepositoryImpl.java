package com.sanedge.ecommerce.repository.role;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.Role;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class RoleCommandRepositoryImpl implements RoleCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<Role> trashed(Long roleId) {
        return db.sql("""
                    UPDATE roles
                    SET deleted_at = CURRENT_TIMESTAMP
                    WHERE role_id = :roleId AND deleted_at IS NULL
                    RETURNING *
                """)
                .bind("roleId", roleId)
                .mapProperties(Role.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<Role> restore(Long roleId) {
        return db.sql("""
                    UPDATE roles
                    SET deleted_at = NULL
                    WHERE role_id = :roleId AND deleted_at IS NOT NULL
                    RETURNING *
                """)
                .bind("roleId", roleId)
                .mapProperties(Role.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long roleId) {
        return db.sql("""
                    DELETE FROM roles
                    WHERE role_id = :roleId AND deleted_at IS NOT NULL
                    RETURNING *
                """)
                .bind("roleId", roleId)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                    UPDATE roles
                    SET deleted_at = NULL
                    WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> deleteAllDeleted() {
        return db.sql("""
                    DELETE FROM roles
                    WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }
}