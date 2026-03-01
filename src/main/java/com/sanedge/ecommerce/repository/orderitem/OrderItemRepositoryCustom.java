package com.sanedge.ecommerce.repository.orderitem;

import com.sanedge.ecommerce.models.OrderItem;
import reactor.core.publisher.Mono;

public interface OrderItemRepositoryCustom {

    Mono<OrderItem> trashed(Long orderItemId);

    Mono<OrderItem> restore(Long orderItemId);

    Mono<Boolean> deletePermanent(Long orderItemId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}