package com.sanedge.ecommerce.service.reviewdetail;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.reviewdetail.CreateReviewDetailRequest;
import com.sanedge.ecommerce.domain.requests.reviewdetail.UpdateReviewDetailRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.reviewdetail.ReviewDetailResponse;
import com.sanedge.ecommerce.domain.responses.reviewdetail.ReviewDetailResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface ReviewDetailService {
    Mono<ApiResponse<List<ReviewDetailResponse>>> create(List<CreateReviewDetailRequest> request);

    Mono<ApiResponse<List<ReviewDetailResponse>>> update(List<UpdateReviewDetailRequest> request);

    Mono<ApiResponse<ReviewDetailResponseDeleteAt>> trash(Integer reviewDetailId);

    Mono<ApiResponse<ReviewDetailResponseDeleteAt>> restore(Integer reviewDetailId);

    Mono<ApiResponse<Boolean>> delete(Integer reviewDetailId);

    Mono<ApiResponse<Boolean>> restoreAll();

    Mono<ApiResponse<Boolean>> deleteAll();
}