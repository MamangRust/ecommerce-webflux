package com.sanedge.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.review.CreateReviewRequest;
import com.sanedge.ecommerce.domain.requests.review.FindAllReview;
import com.sanedge.ecommerce.domain.requests.review.FindAllReviewByMerchant;
import com.sanedge.ecommerce.domain.requests.review.FindAllReviewByProduct;
import com.sanedge.ecommerce.domain.requests.review.UpdateReviewRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewRelationsDetailResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponse;
import com.sanedge.ecommerce.domain.responses.reviews.ReviewResponseDeleteAt;
import com.sanedge.ecommerce.service.review.ReviewCommandService;
import com.sanedge.ecommerce.service.review.ReviewQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/review")
public class ReviewController {

    private final ReviewQueryService reviewQueryService;
    private final ReviewCommandService reviewCommandService;

    @GetMapping("")
    public Mono<ResponseEntity<ApiResponsePagination<List<ReviewResponse>>>> findAll(
            @ModelAttribute FindAllReview req) {
        return reviewQueryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<ReviewResponseDeleteAt>>>> findActive(
            @ModelAttribute FindAllReview req) {
        return reviewQueryService.findActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<ReviewResponseDeleteAt>>>> findTrashed(
            @ModelAttribute FindAllReview req) {
        return reviewQueryService.findTrashed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/product/{productId}")
    public Mono<ResponseEntity<ApiResponsePagination<List<ReviewRelationsDetailResponse>>>> findByProduct(
            @PathVariable Integer productId,
            @ModelAttribute FindAllReviewByProduct req) {
        req.setProductId(productId);

        return reviewQueryService.findByProduct(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/{merchantId}")
    public Mono<ResponseEntity<ApiResponsePagination<List<ReviewRelationsDetailResponse>>>> findByMerchant(
            @PathVariable Integer merchantId,
            @ModelAttribute FindAllReviewByMerchant req) {
        req.setMerchantId(merchantId);

        return reviewQueryService.findByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{reviewId}")
    public Mono<ResponseEntity<ApiResponse<ReviewResponse>>> findById(@PathVariable Integer reviewId) {
        return reviewQueryService.findById(reviewId)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<ReviewResponse>>> create(@Valid @RequestBody CreateReviewRequest request) {
        return reviewCommandService.create(request)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/update/{reviewId}")
    public Mono<ResponseEntity<ApiResponse<ReviewResponse>>> update(
            @PathVariable Integer reviewId,
            @Valid @RequestBody UpdateReviewRequest request) {
        request.setReviewId(reviewId);
        return reviewCommandService.update(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{reviewId}")
    public Mono<ResponseEntity<ApiResponse<ReviewResponseDeleteAt>>> trash(@PathVariable Integer reviewId) {
        return reviewCommandService.trash(reviewId)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{reviewId}")
    public Mono<ResponseEntity<ApiResponse<ReviewResponseDeleteAt>>> restore(@PathVariable Integer reviewId) {
        return reviewCommandService.restore(reviewId)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{reviewId}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deletePermanent(@PathVariable Integer reviewId) {
        return reviewCommandService.delete(reviewId)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAll() {
        return reviewCommandService.restoreAll()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllPermanent() {
        return reviewCommandService.deleteAll()
                .map(ResponseEntity::ok);
    }
}