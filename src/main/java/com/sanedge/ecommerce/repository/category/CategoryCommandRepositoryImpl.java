package com.sanedge.ecommerce.repository.category;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.category.Category;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class CategoryCommandRepositoryImpl implements CategoryCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<Category> trashed(Long categoryId) {
        return db.sql("""
                UPDATE categories
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE category_id = :categoryId AND deleted_at IS NULL
                RETURNING *
            """)
            .bind("categoryId", categoryId)
            .mapProperties(Category.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<Category> restore(Long categoryId) {
        return db.sql("""
                UPDATE categories
                SET deleted_at = NULL
                WHERE category_id = :categoryId AND deleted_at IS NOT NULL
                RETURNING *
            """)
            .bind("categoryId", categoryId)
            .mapProperties(Category.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long categoryId) {
        return db.sql("""
                DELETE FROM categories
                WHERE category_id = :categoryId AND deleted_at IS NOT NULL
            """)
            .bind("categoryId", categoryId)
            .fetch()
            .rowsUpdated()
            .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE categories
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
                DELETE FROM categories
                WHERE deleted_at IS NOT NULL
            """)
            .fetch()
            .rowsUpdated()
            .map(count -> count > 0);
    }
}