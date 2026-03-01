package com.sanedge.ecommerce.repository.product;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.Product;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ProductCommandRepositoryImpl implements ProductCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<Product> trashed(Long productId) {
        return db.sql("""
                    UPDATE products
                    SET deleted_at = CURRENT_TIMESTAMP
                    WHERE product_id = :productId AND deleted_at IS NULL
                    RETURNING *
                """)
                .bind("productId", productId)
                .mapProperties(Product.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<Product> restore(Long productId) {
        return db.sql("""
                    UPDATE products
                    SET deleted_at = NULL
                    WHERE product_id = :productId AND deleted_at IS NOT NULL
                    RETURNING *
                """)
                .bind("productId", productId)
                .mapProperties(Product.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long productId) {
        return db.sql("""
                    DELETE FROM products
                    WHERE product_id = :productId AND deleted_at IS NOT NULL
                    RETURNING *
                """)
                .bind("productId", productId)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                    UPDATE products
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
                    DELETE FROM products
                    WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }

    @Override
    @Transactional
    public Mono<Product> updateCountInStock(Long productId, Integer count) {
        return db.sql("""
                    UPDATE products
                    SET count_in_stock = :count
                    WHERE product_id = :productId AND deleted_at IS NULL
                    RETURNING *
                """)
                .bind("productId", productId)
                .bind("count", count)
                .mapProperties(Product.class)
                .one();
    }
}