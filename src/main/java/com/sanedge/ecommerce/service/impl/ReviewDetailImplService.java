package com.sanedge.ecommerce.service.impl;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.reviewdetail.CreateReviewDetailRequest;
import com.sanedge.ecommerce.domain.requests.reviewdetail.UpdateReviewDetailRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.reviewdetail.ReviewDetailResponse;
import com.sanedge.ecommerce.domain.responses.reviewdetail.ReviewDetailResponseDeleteAt;
import com.sanedge.ecommerce.models.review.ReviewDetail;
import com.sanedge.ecommerce.repository.review_detail.ReviewDetailRepository;
import com.sanedge.ecommerce.service.FileService;
import com.sanedge.ecommerce.service.FolderService;
import com.sanedge.ecommerce.service.reviewdetail.ReviewDetailService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@RequiredArgsConstructor
@Service
public class ReviewDetailImplService implements ReviewDetailService {
    private final ReviewDetailRepository reviewDetailRepository;
    private static final String REVIEW_DETAIL_BASE_PATH = "static/review_detail";

    private final FolderService folderService;
    private final FileService fileService;

    private final Validator validator;

    @Override
    public Mono<ApiResponse<List<ReviewDetailResponse>>> create(List<CreateReviewDetailRequest> requests) {
        try {
            validateRequest(requests);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for create review details", e);
            return Mono.just(ApiResponse.<List<ReviewDetailResponse>>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        return Flux.fromIterable(requests)
                .flatMap(req -> {
                    log.info("🆕 Creating review detail for reviewId={} type={}", req.getReviewId(), req.getType());

                    return Mono.fromCallable(() -> {
                                // Blocking file operation
                                String folderPath = folderService.createFolder(REVIEW_DETAIL_BASE_PATH,
                                        req.getReviewId().toString());
                                if (folderPath == null) {
                                    log.warn("Failed to create folder for reviewId={}", req.getReviewId());
                                    return Optional.<String>empty();
                                }

                                String filePath = folderPath + File.separator + req.getFile().getOriginalFilename();
                                String savedPath = fileService.createFileImage(req.getFile(), filePath);
                                if (savedPath == null) {
                                    log.warn("Failed to save file for reviewId={}", req.getReviewId());
                                    return Optional.<String>empty();
                                }
                                return Optional.of(savedPath);
                            })
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(optPath -> {
                                if (optPath.isEmpty()) {
                                    return Mono.empty(); // Skip this item if failed
                                }

                                ReviewDetail reviewDetail = new ReviewDetail();
                                reviewDetail.setReviewId(req.getReviewId());
                                reviewDetail.setType(req.getType());
                                reviewDetail.setUrl(optPath.get());
                                reviewDetail.setCaption(req.getCaption());
                                reviewDetail.setCreatedAt(LocalDateTime.now());
                                reviewDetail.setUpdatedAt(LocalDateTime.now());

                                return reviewDetailRepository.save(reviewDetail)
                                        .map(ReviewDetailResponse::from);
                            });
                })
                .collectList()
                .map(responses -> {
                    if (responses.isEmpty()) {
                        return ApiResponse.<List<ReviewDetailResponse>>builder()
                                .status("error")
                                .message("Failed to create any review detail")
                                .data(null)
                                .build();
                    }

                    return ApiResponse.<List<ReviewDetailResponse>>builder()
                            .status("success")
                            .message("✅ Review details created successfully!")
                            .data(responses)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to create review details", e);
                    return Mono.just(ApiResponse.<List<ReviewDetailResponse>>builder()
                            .status("error")
                            .message("Internal error while creating review details")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<ReviewDetailResponse>>> update(List<UpdateReviewDetailRequest> requests) {
        try {
            validateRequest(requests);
        } catch (ConstraintViolationException e) {
            log.error("❌ Validation failed for update review details", e);
            return Mono.just(ApiResponse.<List<ReviewDetailResponse>>builder()
                    .status("error")
                    .message(e.getMessage())
                    .data(null)
                    .build());
        }

        return Flux.fromIterable(requests)
                .flatMap(req -> {
                    log.info("✏️ Updating review detail id={}", req.getReviewDetailId());

                    return reviewDetailRepository.findById(req.getReviewDetailId().longValue())
                            .switchIfEmpty(Mono.defer(() -> {
                                log.warn("Review detail not found id={}", req.getReviewDetailId());
                                return Mono.empty();
                            }))
                            .flatMap(reviewDetail -> {
                                return Mono.fromCallable(() -> {
                                            // Blocking file operation
                                            if (reviewDetail.getUrl() != null) {
                                                fileService.deleteFileImage(reviewDetail.getUrl());
                                            }

                                            String folderPath = folderService.createFolder(REVIEW_DETAIL_BASE_PATH,
                                                    reviewDetail.getReviewId().toString());
                                            String filePath = folderPath + File.separator
                                                    + req.getFile().getOriginalFilename();
                                            return fileService.createFileImage(req.getFile(), filePath);
                                        })
                                        .subscribeOn(Schedulers.boundedElastic())
                                        .flatMap(savedPath -> {
                                            reviewDetail.setType(req.getType());
                                            reviewDetail.setUrl(savedPath);
                                            reviewDetail.setCaption(req.getCaption());
                                            reviewDetail.setUpdatedAt(LocalDateTime.now());

                                            return reviewDetailRepository.save(reviewDetail)
                                                    .map(ReviewDetailResponse::from);
                                        });
                            });
                })
                .collectList()
                .map(responses -> {
                    if (responses.isEmpty()) {
                        return ApiResponse.<List<ReviewDetailResponse>>builder()
                                .status("error")
                                .message("Failed to update any review detail")
                                .data(null)
                                .build();
                    }

                    return ApiResponse.<List<ReviewDetailResponse>>builder()
                            .status("success")
                            .message("✅ Review details updated successfully!")
                            .data(responses)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to update review details", e);
                    return Mono.just(ApiResponse.<List<ReviewDetailResponse>>builder()
                            .status("error")
                            .message("Internal error while updating review details")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ReviewDetailResponseDeleteAt>> trash(Integer reviewDetailId) {
        log.info("🗑️ Trashing review detail id={}", reviewDetailId);

        return reviewDetailRepository.trashed(reviewDetailId.longValue())
                .map(trashed -> ApiResponse.<ReviewDetailResponseDeleteAt>builder()
                        .status("success")
                        .message("🗑️ Review detail trashed successfully!")
                        .data(ReviewDetailResponseDeleteAt.from(trashed))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to trash review detail id={}", reviewDetailId, e);
                    return Mono.just(ApiResponse.<ReviewDetailResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to trash review detail: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ReviewDetailResponseDeleteAt>> restore(Integer reviewDetailId) {
        log.info("♻️ Restoring review detail id={}", reviewDetailId);

        return reviewDetailRepository.restore(reviewDetailId.longValue())
                .map(restored -> ApiResponse.<ReviewDetailResponseDeleteAt>builder()
                        .status("success")
                        .message("♻️ Review detail restored successfully!")
                        .data(ReviewDetailResponseDeleteAt.from(restored))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore review detail id={}", reviewDetailId, e);
                    return Mono.just(ApiResponse.<ReviewDetailResponseDeleteAt>builder()
                            .status("error")
                            .message("Failed to restore review detail: " + e.getMessage())
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> delete(Integer reviewDetailId) {
        log.info("🧨 Permanently deleting review detail id={}", reviewDetailId);

        return reviewDetailRepository.deletePermanent(reviewDetailId.longValue())
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🧨 Review detail permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to permanently delete review detail id={}", reviewDetailId, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to permanently delete review detail: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> restoreAll() {
        log.info("🔄 Restoring ALL trashed review details");

        return reviewDetailRepository.restoreAllDeleted()
                .map(restored -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("🔄 All review details restored successfully!")
                        .data(restored)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to restore all review details", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to restore all review details: " + e.getMessage())
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAll() {
        log.info("💣 Permanently deleting ALL trashed review details");

        return reviewDetailRepository.deleteAllDeleted()
                .map(deleted -> ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("💣 All review details permanently deleted!")
                        .data(deleted)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete all review details", e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete all review details: " + e.getMessage())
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