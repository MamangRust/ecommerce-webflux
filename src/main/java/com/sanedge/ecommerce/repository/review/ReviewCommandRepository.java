package com.sanedge.ecommerce.repository.review;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.review.Review;

@Repository
public interface ReviewCommandRepository extends R2dbcRepository<Review, Long>, ReviewCommandRepositoryCustom {
}
