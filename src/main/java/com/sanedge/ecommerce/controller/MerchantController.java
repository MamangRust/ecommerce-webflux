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

import com.sanedge.ecommerce.domain.requests.merchant.CreateMerchantRequest;
import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.requests.merchant.UpdateMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponse;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponseDeleteAt;
import com.sanedge.ecommerce.service.merchant.MerchantCommandService;
import com.sanedge.ecommerce.service.merchant.MerchantQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant")
public class MerchantController {
    private final MerchantQueryService merchantQueryService;
    private final MerchantCommandService merchantCommandService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantResponse>>>> findAll(
            @ModelAttribute FindAllMerchantRequest req) {
        return merchantQueryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantResponseDeleteAt>>>> findByActive(
            @ModelAttribute FindAllMerchantRequest req) {
        return merchantQueryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantResponseDeleteAt>>>> findByTrashed(
            @ModelAttribute FindAllMerchantRequest req) {
        return merchantQueryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantResponse>>> findById(@PathVariable Integer id) {
        return merchantQueryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<MerchantResponse>>> createMerchant(
            @Valid @RequestBody CreateMerchantRequest req) {
        return merchantCommandService.createMerchant(req)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/update/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantResponse>>> updateMerchant(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateMerchantRequest req) {
        req.setMerchantId(id);

        return merchantCommandService.updateMerchant(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantResponseDeleteAt>>> trashedMerchant(@PathVariable Integer id) {
        return merchantCommandService.trashedMerchant(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantResponseDeleteAt>>> restoreMerchant(@PathVariable Integer id) {
        return merchantCommandService.restoreMerchant(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteMerchantPermanent(@PathVariable Integer id) {
        return merchantCommandService.deleteMerchantPermanent(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAllMerchant() {
        return merchantCommandService.restoreAllMerchant()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllMerchantPermanent() {
        return merchantCommandService.deleteAllMerchantPermanent()
                .map(ResponseEntity::ok);
    }
}