package com.sanedge.ecommerce.repository.order;

import java.util.ArrayList;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.OrderItem;
import com.sanedge.ecommerce.models.order.OrderRelation;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class OrderQueryRepositoryImpl implements OrderQueryRepositoryCustom {

    private final DatabaseClient databaseClient;

    @Override
    @Transactional(readOnly = true)
    public Mono<OrderRelation> findOrderRelations(Long orderId) {
        String sql = """
                    SELECT o.order_id, o.user_id, o.merchant_id, o.total_price,
                           oi.order_item_id, oi.product_id, oi.quantity, oi.price
                    FROM orders o
                    LEFT JOIN order_items oi ON o.order_id = oi.order_id AND oi.deleted_at IS NULL
                    WHERE o.order_id = :orderId
                      AND o.deleted_at IS NULL
                """;

        return databaseClient.sql(sql)
                .bind("orderId", orderId)
                .map((row, meta) -> {
                    Object[] result = new Object[8];
                    result[0] = row.get("order_id", Long.class);
                    result[1] = row.get("user_id", Integer.class);
                    result[2] = row.get("merchant_id", Integer.class);
                    result[3] = row.get("total_price", Integer.class);

                    result[4] = row.get("order_item_id", Long.class);
                    result[5] = row.get("product_id", Integer.class);
                    result[6] = row.get("quantity", Integer.class);
                    result[7] = row.get("price", Integer.class);
                    return result;
                })
                .all()
                .collectList()
                .map(rows -> {
                    if (rows.isEmpty()) {
                        return null;
                    }

                    Object[] firstRow = rows.get(0);

                    OrderRelation orderRelation = new OrderRelation();
                    orderRelation.setOrderId((Long) firstRow[0]);
                    orderRelation.setUserId((Integer) firstRow[1]);
                    orderRelation.setMerchantId((Integer) firstRow[2]);
                    orderRelation.setTotalPrice((Integer) firstRow[3]);
                    orderRelation.setOrderItems(new ArrayList<>());

                    for (Object[] row : rows) {
                        Long itemId = (Long) row[4];
                        if (itemId != null) {
                            OrderItem item = new OrderItem();
                            item.setOrderItemId(itemId);
                            item.setOrderId(((Long) row[0]).intValue()); // Ambil dari kolom order_id
                            item.setProductId((Integer) row[5]);
                            item.setQuantity((Integer) row[6]);
                            item.setPrice((Integer) row[7]);
                            orderRelation.getOrderItems().add(item);
                        }
                    }

                    return orderRelation;
                });
    }
}