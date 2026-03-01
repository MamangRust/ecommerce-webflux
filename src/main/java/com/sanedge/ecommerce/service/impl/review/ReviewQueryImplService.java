package com.sanedge.ecommerce.service.impl.review;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.review.FindAllReview;
import com.sanedge.ecommerce.domain.requests.review.FindAllReviewByMerchant;
import com.sanedge.ecommerce.domain.requests.review.FindAllReviewByProduct;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewRelationsDetailResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponseDeleteAt;
import com.sanedge.ecommerce.repository.review.ReviewQueryRepository;
import com.sanedge.ecommerce.service.review.ReviewQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class ReviewQueryImplService implements ReviewQueryService {

        private final ReviewQueryRepository reviewQueryRepository;

        @Override
        public Mono<ApiResponsePagination<List<ReviewResponse>>> findAll(FindAllReview req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Searching all reviews | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<ReviewResponse>> reviewsMono = reviewQueryRepository
                                .findReviews(keyword, pageSize, offset)
                                .map(ReviewResponse::from)
                                .collectList();

                Mono<Long> countMono = reviewQueryRepository.countAllReviews(keyword);

                return buildPaginationResponse(reviewsMono, countMono, page, pageSize, "Reviews retrieved successfully")
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve all reviews", e);
                                        return Mono.just(ApiResponsePagination.<List<ReviewResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve reviews")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<ReviewResponseDeleteAt>>> findActive(FindAllReview req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Searching active reviews | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<ReviewResponseDeleteAt>> reviewsMono = reviewQueryRepository
                                .findActiveReviews(keyword, pageSize, offset)
                                .map(ReviewResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = reviewQueryRepository.countActiveReviews(keyword);

                return Mono.zip(reviewsMono, countMono)
                                .map(tuple -> {
                                        List<ReviewResponseDeleteAt> reviews = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} active reviews", reviews.size());
                                        return ApiResponsePagination.<List<ReviewResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Active reviews retrieved successfully")
                                                        .data(reviews)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve active reviews", e);
                                        return Mono.just(ApiResponsePagination.<List<ReviewResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve active reviews")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<ReviewResponseDeleteAt>>> findTrashed(FindAllReview req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🗑️ Searching trashed reviews | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<ReviewResponseDeleteAt>> reviewsMono = reviewQueryRepository
                                .findTrashedReviews(keyword, pageSize, offset)
                                .map(ReviewResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = reviewQueryRepository.countTrashedReviews(keyword);

                return Mono.zip(reviewsMono, countMono)
                                .map(tuple -> {
                                        List<ReviewResponseDeleteAt> reviews = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("🗑️ Found {} trashed reviews", reviews.size());
                                        return ApiResponsePagination.<List<ReviewResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Trashed reviews retrieved successfully")
                                                        .data(reviews)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve trashed reviews", e);
                                        return Mono.just(ApiResponsePagination.<List<ReviewResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve trashed reviews")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<ReviewRelationsDetailResponse>>> findByMerchant(
                        FindAllReviewByMerchant req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🏪 Searching reviews by merchantId={} | rating={}, Page={}, Size={}",
                                req.getMerchantId(), req.getRating(), page + 1, pageSize);

                Mono<List<ReviewRelationsDetailResponse>> reviewsMono = reviewQueryRepository
                                .findByMerchantId(req.getMerchantId(), req.getRating(), keyword, pageSize, offset)
                                .map(ReviewRelationsDetailResponse::from)
                                .collectList();

                Mono<Long> countMono = reviewQueryRepository.countByMerchantId(req.getMerchantId(), req.getRating(),
                                keyword);

                return Mono.zip(reviewsMono, countMono)
                                .map(tuple -> {
                                        List<ReviewRelationsDetailResponse> reviews = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} reviews for merchantId={}", reviews.size(),
                                                        req.getMerchantId());
                                        return ApiResponsePagination.<List<ReviewRelationsDetailResponse>>builder()
                                                        .status("success")
                                                        .message("Merchant reviews retrieved successfully")
                                                        .data(reviews)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve reviews by merchantId={}", req.getMerchantId(),
                                                        e);
                                        return Mono.just(ApiResponsePagination
                                                        .<List<ReviewRelationsDetailResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve reviews by merchant")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<ReviewRelationsDetailResponse>>> findByProduct(
                        FindAllReviewByProduct req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("📦 Searching reviews by productId={} | rating={}, Page={}, Size={}",
                                req.getProductId(), req.getRating(), page + 1, pageSize);

                Mono<List<ReviewRelationsDetailResponse>> reviewsMono = reviewQueryRepository
                                .findByProductId(req.getProductId(), req.getRating(), keyword, pageSize, offset)
                                .map(ReviewRelationsDetailResponse::from)
                                .collectList();

                Mono<Long> countMono = reviewQueryRepository.countByProductId(req.getProductId(), req.getRating(),
                                keyword);

                return Mono.zip(reviewsMono, countMono)
                                .map(tuple -> {
                                        List<ReviewRelationsDetailResponse> reviews = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} reviews for productId={}", reviews.size(),
                                                        req.getProductId());
                                        return ApiResponsePagination.<List<ReviewRelationsDetailResponse>>builder()
                                                        .status("success")
                                                        .message("Product reviews retrieved successfully")
                                                        .data(reviews)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve reviews by productId={}", req.getProductId(),
                                                        e);
                                        return Mono.just(ApiResponsePagination
                                                        .<List<ReviewRelationsDetailResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve reviews by product")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponse<ReviewResponse>> findById(Integer reviewId) {
                log.info("🔍 Finding review by id={}", reviewId);

                return reviewQueryRepository.findById(reviewId.longValue())
                                .map(review -> ApiResponse.<ReviewResponse>builder()
                                                .status("success")
                                                .message("Review retrieved successfully")
                                                .data(ReviewResponse.from(review))
                                                .build())
                                .switchIfEmpty(Mono.defer(() -> {
                                        log.warn("⚠️ Review not found with id={}", reviewId);
                                        return Mono.just(ApiResponse.<ReviewResponse>builder()
                                                        .status("error")
                                                        .message("Review not found")
                                                        .data(null)
                                                        .build());
                                }))
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch review by id={}", reviewId, e);
                                        return Mono.just(ApiResponse.<ReviewResponse>builder()
                                                        .status("error")
                                                        .message("Failed to fetch review")
                                                        .data(null)
                                                        .build());
                                });
        }

        private <T> Mono<ApiResponsePagination<List<T>>> buildPaginationResponse(
                        Mono<List<T>> dataMono, Mono<Long> countMono, int page, int pageSize, String successMessage) {
                return Mono.zip(dataMono, countMono)
                                .map(tuple -> {
                                        List<T> data = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} items", data.size());
                                        return ApiResponsePagination.<List<T>>builder()
                                                        .status("success")
                                                        .message(successMessage)
                                                        .data(data)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                });
        }
}