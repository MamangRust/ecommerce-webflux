package com.sanedge.ecommerce.service.impl.review;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.review.CreateReviewRequest;
import com.sanedge.ecommerce.domain.requests.review.UpdateReviewRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponseDeleteAt;
import com.sanedge.ecommerce.exception.ResourceNotFoundException;
import com.sanedge.ecommerce.models.review.Review;
import com.sanedge.ecommerce.repository.review.ReviewCommandRepository;
import com.sanedge.ecommerce.repository.review.ReviewQueryRepository;
import com.sanedge.ecommerce.service.review.ReviewCommandService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class ReviewCommandImplService implements ReviewCommandService {
    private final ReviewQueryRepository reviewQueryRepository;
    private final ReviewCommandRepository reviewCommandRepository;
    private final Validator validator;

    @Override
    public Mono<ApiResponse<ReviewResponse>> create(CreateReviewRequest request) {
        try {
            validateRequest(request);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for create review: {}", request.getProductId(), e);
            return Mono.just(ApiResponse.<ReviewResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        log.info("🆕 Creating review for productId={}, userId={}", request.getProductId(), request.getUserId());

        Review review = new Review();
        review.setUserId(request.getUserId());
        review.setProductId(request.getProductId());
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCreatedAt(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());

        return reviewCommandRepository.save(review)
                .map(savedReview -> {
                    log.info("✅ Review created successfully id={}", savedReview.getReviewId());
                    return ApiResponse.<ReviewResponse>builder()
                            .status("success")
                            .message("✅ Review created successfully!")
                            .data(ReviewResponse.from(savedReview))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to create review", e);
                    return Mono.just(ApiResponse.<ReviewResponse>builder()
                            .status("error")
                            .message("Failed to create review")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ReviewResponse>> update(UpdateReviewRequest request) {
        try {
            validateRequest(request);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for update review: {}", request.getReviewId(), e);
            return Mono.just(ApiResponse.<ReviewResponse>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        if (request.getReviewId() == null) {
            log.error("❌ Review update failed. review_id is null");
            return Mono.just(ApiResponse.<ReviewResponse>builder()
                    .status("error")
                    .message("review_id is required")
                    .data(null)
                    .build());
        }

        log.info("🔄 Updating review id={}", request.getReviewId());

        return reviewQueryRepository.findById(request.getReviewId().longValue())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Review not found")))
                .flatMap(review -> {
                    review.setComment(request.getComment());
                    review.setRating(request.getRating());
                    review.setUpdatedAt(LocalDateTime.now());
                    return reviewCommandRepository.save(review);
                })
                .map(updatedReview -> {
                    log.info("✅ Review updated successfully id={}", updatedReview.getReviewId());
                    return ApiResponse.<ReviewResponse>builder()
                            .status("success")
                            .message("✅ Review updated successfully!")
                            .data(ReviewResponse.from(updatedReview))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to update review id={}", request.getReviewId(), e);
                    return Mono.just(ApiResponse.<ReviewResponse>builder()
                            .status("error")
                            .message("Failed to update review")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ReviewResponseDeleteAt>> trash(Integer id) {
        log.info("🗑️ Trashing review id={}", id);

        return reviewCommandRepository.trashed(id.longValue())
                .map(review -> ApiResponse.<ReviewResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Review trashed successfully!")
                        .data(ReviewResponseDeleteAt.from(review))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash review id={}", id, e);
                    return Mono.just(ApiResponse.<ReviewResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash review")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ReviewResponseDeleteAt>> restore(Integer id) {
        log.info("♻️ Restoring review id={}", id);

        return reviewCommandRepository.restore(id.longValue())
                .map(review -> ApiResponse.<ReviewResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Review restored successfully!")
                        .data(ReviewResponseDeleteAt.from(review))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore review id={}", id, e);
                    return Mono.just(ApiResponse.<ReviewResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore review")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> delete(Integer id) {
        log.info("🧨 Permanently deleting review id={}", id);

        return reviewCommandRepository.deletePermanent(id.longValue())
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Review permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete review id={}", id, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete review")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAll() {
        log.info("🔄 Restoring ALL trashed reviews");

        return reviewCommandRepository.restoreAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All reviews restored successfully!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all reviews", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all reviews")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed reviews");

        return reviewCommandRepository.deleteAllDeleted()
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All reviews permanently deleted!")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all reviews", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all reviews")
                            .data(false)
                            .build());
                });
    }

    private <T> void validateRequest(T req) {
        Set<ConstraintViolation<T>> violations = validator.validate(req);
        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (ConstraintViolation<T> violation : violations) {
                sb.append(violation.getPropertyPath()).append(": ").append(violation.getMessage()).append("; ");
            }
            log.error("Validation failed: {}", sb);
            throw new ConstraintViolationException("Validation failed: " + sb, violations);
        }
    }
}