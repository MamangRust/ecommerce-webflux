package com.sanedge.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.reviewdetail.CreateReviewDetailRequest;
import com.sanedge.ecommerce.domain.requests.reviewdetail.UpdateReviewDetailRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.reviewdetail.ReviewDetailResponse;
import com.sanedge.ecommerce.domain.responses.reviewdetail.ReviewDetailResponseDeleteAt;
import com.sanedge.ecommerce.service.reviewdetail.ReviewDetailService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/review-details")
public class ReviewDetailController {

    private final ReviewDetailService reviewDetailService;

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<ApiResponse<List<ReviewDetailResponse>>>> create(
            @Valid @ModelAttribute List<CreateReviewDetailRequest> request) {
        return reviewDetailService.create(request)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<ApiResponse<List<ReviewDetailResponse>>>> update(
            @Valid @ModelAttribute List<UpdateReviewDetailRequest> request) {
        return reviewDetailService.update(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{reviewDetailId}")
    public Mono<ResponseEntity<ApiResponse<ReviewDetailResponseDeleteAt>>> trash(
            @PathVariable Integer reviewDetailId) {
        return reviewDetailService.trash(reviewDetailId)
                .map(ResponseEntity::ok);
    }

    @PatchMapping("/restore/{reviewDetailId}")
    public Mono<ResponseEntity<ApiResponse<ReviewDetailResponseDeleteAt>>> restore(
            @PathVariable Integer reviewDetailId) {
        return reviewDetailService.restore(reviewDetailId)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{reviewDetailId}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> delete(@PathVariable Integer reviewDetailId) {
        return reviewDetailService.delete(reviewDetailId)
                .map(ResponseEntity::ok);
    }

    @PatchMapping("/restore-all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAll() {
        return reviewDetailService.restoreAll()
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/delete-all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAll() {
        return reviewDetailService.deleteAll()
                .map(ResponseEntity::ok);
    }
}