package com.sanedge.ecommerce.service.review;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.review.FindAllReview;
import com.sanedge.ecommerce.domain.requests.review.FindAllReviewByMerchant;
import com.sanedge.ecommerce.domain.requests.review.FindAllReviewByProduct;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewRelationsDetailResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface ReviewQueryService {
        Mono<ApiResponsePagination<List<ReviewResponse>>> findAll(FindAllReview findAllReview);

        Mono<ApiResponsePagination<List<ReviewResponseDeleteAt>>> findActive(FindAllReview findAllReview);

        Mono<ApiResponsePagination<List<ReviewResponseDeleteAt>>> findTrashed(FindAllReview findAllReview);

        Mono<ApiResponsePagination<List<ReviewRelationsDetailResponse>>> findByMerchant(
                        FindAllReviewByMerchant findAllReviewByMerchant);

        Mono<ApiResponsePagination<List<ReviewRelationsDetailResponse>>> findByProduct(
                        FindAllReviewByProduct findAllReviewByProduct);

        Mono<ApiResponse<ReviewResponse>> findById(Integer reviewId);
}