package com.sanedge.ecommerce.repository.product;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.Product;

@Repository
public interface ProductCommandRepository extends R2dbcRepository<Product, Long>, ProductCommandRepositoryCustom {
}