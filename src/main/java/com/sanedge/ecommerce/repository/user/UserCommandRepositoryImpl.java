package com.sanedge.ecommerce.repository.user;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.User;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class UserCommandRepositoryImpl implements UserCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<User> trashed(Long userId) {
        return db.sql("""
                    UPDATE users
                    SET deleted_at = CURRENT_TIMESTAMP
                    WHERE id = :userId AND deleted_at IS NULL
                    RETURNING *
                """)
                .bind("userId", userId)
                .mapProperties(User.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<User> restore(Long userId) {
        return db.sql("""
                    UPDATE users
                    SET deleted_at = NULL
                    WHERE id = :userId AND deleted_at IS NOT NULL
                    RETURNING *
                """)
                .bind("userId", userId)
                .mapProperties(User.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long userId) {
        return db.sql("""
                    DELETE FROM users
                    WHERE id = :userId AND deleted_at IS NOT NULL
                    RETURNING *
                """)
                .bind("userId", userId)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                    UPDATE users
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
                    DELETE FROM users
                    WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }
}