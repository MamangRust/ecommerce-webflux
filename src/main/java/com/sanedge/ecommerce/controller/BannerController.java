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

import com.sanedge.ecommerce.domain.requests.banner.CreateBannerRequest;
import com.sanedge.ecommerce.domain.requests.banner.FindAllBannerRequest;
import com.sanedge.ecommerce.domain.requests.banner.UpdateBannerRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponse;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponseDeleteAt;
import com.sanedge.ecommerce.service.banner.BannerCommandService;
import com.sanedge.ecommerce.service.banner.BannerQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/banner")
public class BannerController {
    private final BannerQueryService bannerQueryService;
    private final BannerCommandService bannerCommandService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<BannerResponse>>>> findAll(
            @ModelAttribute FindAllBannerRequest req) {
        return bannerQueryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<BannerResponseDeleteAt>>>> findByActive(
            @ModelAttribute FindAllBannerRequest req) {
        return bannerQueryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<BannerResponseDeleteAt>>>> findByTrashed(
            @ModelAttribute FindAllBannerRequest req) {
        return bannerQueryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<BannerResponse>>> findById(@PathVariable Integer id) {
        return bannerQueryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<BannerResponse>>> createBanner(
            @Valid @RequestBody CreateBannerRequest req) {
        return bannerCommandService.createBanner(req)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/update/{id}")
    public Mono<ResponseEntity<ApiResponse<BannerResponse>>> updateBanner(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateBannerRequest req) {
        req.setBannerID(id);

        return bannerCommandService.updateBanner(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<BannerResponseDeleteAt>>> trashedBanner(@PathVariable Integer id) {
        return bannerCommandService.trashedBanner(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<BannerResponseDeleteAt>>> restoreBanner(@PathVariable Integer id) {
        return bannerCommandService.restoreBanner(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteBannerPermanent(@PathVariable Integer id) {
        return bannerCommandService.deleteBannerPermanent(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAllBanner() {
        return bannerCommandService.restoreAllBanner()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllBannerPermanent() {
        return bannerCommandService.deleteAllBannerPermanent()
                .map(ResponseEntity::ok);
    }
}