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

import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.requests.merchantdetail.CreateMerchantDetailRequest;
import com.sanedge.ecommerce.domain.requests.merchantdetail.UpdateMerchantDetailRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailRelationResponse;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailRelationResponseDeleteAt;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailResponse;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailResponseDeleteAt;
import com.sanedge.ecommerce.service.merchantdetail.MerchantDetailCommandService;
import com.sanedge.ecommerce.service.merchantdetail.MerchantDetailQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant-detail")
public class MerchantDetailController {

    private final MerchantDetailQueryService queryService;
    private final MerchantDetailCommandService commandService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantDetailRelationResponse>>>> findAll(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantDetailRelationResponse>>> findById(@PathVariable Integer id) {
        return queryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantDetailRelationResponseDeleteAt>>>> findByActive(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantDetailRelationResponseDeleteAt>>>> findByTrashed(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<MerchantDetailResponse>>> createMerchant(
            @Valid @RequestBody CreateMerchantDetailRequest req) {
        return commandService.createMerchant(req)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/update/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantDetailResponse>>> updateMerchant(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateMerchantDetailRequest req) {
        req.setMerchantDetailId(id);
        return commandService.updateMerchant(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantDetailResponseDeleteAt>>> trashedMerchant(@PathVariable Integer id) {
        return commandService.trashedMerchant(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantDetailResponseDeleteAt>>> restoreMerchant(@PathVariable Integer id) {
        return commandService.restoreMerchant(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteMerchantPermanent(@PathVariable Integer id) {
        return commandService.deleteMerchantPermanent(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAllMerchant() {
        return commandService.restoreAllMerchant()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllMerchantPermanent() {
        return commandService.deleteAllMerchantPermanent()
                .map(ResponseEntity::ok);
    }
}