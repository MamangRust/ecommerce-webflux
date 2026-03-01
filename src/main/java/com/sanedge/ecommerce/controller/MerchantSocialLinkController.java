package com.sanedge.ecommerce.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.merchantsociallink.CreateMerchantSocialRequest;
import com.sanedge.ecommerce.domain.requests.merchantsociallink.UpdateMerchantSocialRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantsociallink.MerchantSocialMediaLinkResponse;
import com.sanedge.ecommerce.domain.responses.merchantsociallink.MerchantSocialMediaLinkResponseDeleteAt;
import com.sanedge.ecommerce.service.MerchantSocialLinkService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/merchant-social-link")
public class MerchantSocialLinkController {

    private final MerchantSocialLinkService service;

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<MerchantSocialMediaLinkResponse>>> create(
            @RequestBody CreateMerchantSocialRequest request) {
        return service.create(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/update/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantSocialMediaLinkResponse>>> update(
            @PathVariable Integer id,
            @RequestBody UpdateMerchantSocialRequest request) {
        request.setId(id);
        return service.update(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trash/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantSocialMediaLinkResponseDeleteAt>>> trash(
            @PathVariable Integer id) {
        return service.trash(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantSocialMediaLinkResponseDeleteAt>>> restore(
            @PathVariable Integer id) {
        return service.restore(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/delete/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> delete(
            @PathVariable Integer id) {
        return service.delete(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAll() {
        return service.restoreAll()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/delete/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAll() {
        return service.deleteAll()
                .map(ResponseEntity::ok);
    }
}