package com.sanedge.ecommerce.repository.order;

import com.sanedge.ecommerce.models.order.Order;
import reactor.core.publisher.Mono;

public interface OrderCommandRepositoryCustom {

    Mono<Order> trashed(Long orderId);

    Mono<Order> restore(Long orderId);

    Mono<Boolean> deletePermanent(Long orderId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}