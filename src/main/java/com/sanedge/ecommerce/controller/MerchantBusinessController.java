package com.sanedge.ecommerce.controller;

import java.util.List;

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
import com.sanedge.ecommerce.domain.requests.merchantbusiness.CreateMerchantBusinessRequest;
import com.sanedge.ecommerce.domain.requests.merchantbusiness.UpdateMerchantBusinessRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponse;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponseDeleteAt;
import com.sanedge.ecommerce.service.merchantbusiness.MerchantBusinessCommandService;
import com.sanedge.ecommerce.service.merchantbusiness.MerchantBusinessQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant-business")
public class MerchantBusinessController {
    private final MerchantBusinessQueryService queryService;
    private final MerchantBusinessCommandService commandService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantBusinessResponse>>>> findAll(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantBusinessResponse>>> findById(
            @PathVariable Integer id) {
        return queryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantBusinessResponseDeleteAt>>>> findByActive(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantBusinessResponseDeleteAt>>>> findByTrashed(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<MerchantBusinessResponse>>> create(
            @Valid @RequestBody CreateMerchantBusinessRequest req) {
        return commandService.createMerchantBusiness(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/update/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantBusinessResponse>>> update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateMerchantBusinessRequest req) {
        req.setMerchantBusinessInfoId(id);
        return commandService.updateMerchantBusiness(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantBusinessResponseDeleteAt>>> trashed(
            @PathVariable Integer id) {
        return commandService.trashedMerchantBusiness(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantBusinessResponseDeleteAt>>> restore(
            @PathVariable Integer id) {
        return commandService.restoreMerchantBusiness(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deletePermanent(
            @PathVariable Integer id) {
        return commandService.deleteMerchantBusinessPermanent(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAll() {
        return commandService.restoreAllMerchantBusiness()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllPermanent() {
        return commandService.deleteAllMerchantBusinessPermanent()
                .map(ResponseEntity::ok);
    }
}