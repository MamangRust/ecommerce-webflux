package com.sanedge.ecommerce.repository.orderitem;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.OrderItem;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class OrderItemRepositoryImpl implements OrderItemRepositoryCustom {

    private final DatabaseClient db;

    @Override
    public Mono<OrderItem> trashed(Long orderItemId) {
        return db.sql("""
                UPDATE order_items
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE order_item_id = :id AND deleted_at IS NULL
                RETURNING *
                """)
                .bind("id", orderItemId)
                .mapProperties(OrderItem.class)
                .one();
    }

    @Override
    public Mono<OrderItem> restore(Long orderItemId) {
        return db.sql("""
                UPDATE order_items
                SET deleted_at = NULL
                WHERE order_item_id = :id AND deleted_at IS NOT NULL
                RETURNING *
                """)
                .bind("id", orderItemId)
                .mapProperties(OrderItem.class)
                .one();
    }

    @Override
    public Mono<Boolean> deletePermanent(Long orderItemId) {
        return db.sql("""
                DELETE FROM order_items
                WHERE order_item_id = :id AND deleted_at IS NOT NULL
                RETURNING *
                """)
                .bind("id", orderItemId)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }

    @Override
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE order_items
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
                DELETE FROM order_items
                WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }
}