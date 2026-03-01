package com.sanedge.ecommerce.repository.orderitem;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.OrderItem;

import reactor.core.publisher.Flux;

@Repository
public interface OrderItemRepository
        extends R2dbcRepository<OrderItem, Long>, OrderItemRepositoryCustom {

    @Query(value = """
            SELECT * FROM order_items
            WHERE order_id = :orderId
              AND deleted_at IS NULL
            """)
    Flux<OrderItem> findOrderItemByOrder(@Param("orderId") Long orderId);
}
