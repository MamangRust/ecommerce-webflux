package com.sanedge.ecommerce.repository.order;

import com.sanedge.ecommerce.models.order.OrderRelation;

import reactor.core.publisher.Mono;

public interface OrderQueryRepositoryCustom {
    Mono<OrderRelation> findOrderRelations(Long orderId);
}