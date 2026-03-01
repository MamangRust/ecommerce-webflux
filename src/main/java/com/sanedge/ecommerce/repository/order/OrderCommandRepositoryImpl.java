package com.sanedge.ecommerce.repository.order;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.order.Order;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class OrderCommandRepositoryImpl implements OrderCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    public Mono<Order> trashed(Long orderId) {
        return db.sql("""
                UPDATE orders
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE order_id = :id AND deleted_at IS NULL
                RETURNING *
                """)
                .bind("id", orderId)
                .mapProperties(Order.class)
                .one();
    }

    @Override
    public Mono<Order> restore(Long orderId) {
        return db.sql("""
                UPDATE orders
                SET deleted_at = NULL
                WHERE order_id = :id AND deleted_at IS NOT NULL
                RETURNING *
                """)
                .bind("id", orderId)
                .mapProperties(Order.class)
                .one();
    }

    @Override
    public Mono<Boolean> deletePermanent(Long orderId) {
        return db.sql("""
                DELETE FROM orders
                WHERE order_id = :id AND deleted_at IS NOT NULL
                RETURNING *
                """)
                .bind("id", orderId)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }

    @Override
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE orders
                SET deleted_at = NULL
                WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }

    @Override
    public Mono<Boolean> deleteAllDeleted() {
        return db.sql("""
                DELETE FROM orders
                WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }
}