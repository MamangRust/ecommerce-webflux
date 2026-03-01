package com.sanedge.ecommerce.service.review;

import com.sanedge.ecommerce.domain.requests.review.CreateReviewRequest;
import com.sanedge.ecommerce.domain.requests.review.UpdateReviewRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface ReviewCommandService {
    Mono<ApiResponse<ReviewResponse>> create(CreateReviewRequest request);

    Mono<ApiResponse<ReviewResponse>> update(UpdateReviewRequest request);

    Mono<ApiResponse<ReviewResponseDeleteAt>> trash(Integer id);

    Mono<ApiResponse<ReviewResponseDeleteAt>> restore(Integer id);

    Mono<ApiResponse<Boolean>> delete(Integer id);

    Mono<ApiResponse<Boolean>> restoreAll();

    Mono<ApiResponse<Boolean>> deleteAll();
}