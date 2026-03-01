package com.sanedge.ecommerce.repository.review_detail;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.review.ReviewDetail;

@Repository
public interface ReviewDetailRepository
        extends R2dbcRepository<ReviewDetail, Long>, ReviewDetailRepositoryCustom {
}
