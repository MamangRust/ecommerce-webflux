package com.sanedge.ecommerce.repository.order;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.order.Order;

@Repository
public interface OrderCommandRepository extends
        R2dbcRepository<Order, Long>,
        OrderCommandRepositoryCustom {
}