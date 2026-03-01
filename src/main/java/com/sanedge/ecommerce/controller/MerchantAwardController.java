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
import com.sanedge.ecommerce.domain.requests.merchantawrd.CreateMerchantAwardRequest;
import com.sanedge.ecommerce.domain.requests.merchantawrd.UpdateMerchantAwardRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponse;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponseDeleteAt;
import com.sanedge.ecommerce.service.merchantaward.MerchantAwardCommandService;
import com.sanedge.ecommerce.service.merchantaward.MerchantAwardQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/merchant-award")
public class MerchantAwardController {

    private final MerchantAwardQueryService queryService;
    private final MerchantAwardCommandService commandService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantAwardResponse>>>> findAll(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantAwardResponse>>> findById(
            @PathVariable Integer id) {
        return queryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantAwardResponseDeleteAt>>>> findByActive(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantAwardResponseDeleteAt>>>> findByTrashed(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<MerchantAwardResponse>>> create(
            @Valid @RequestBody CreateMerchantAwardRequest req) {
        return commandService.createMerchantAward(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/update/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantAwardResponse>>> update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateMerchantAwardRequest req) {
        req.setMerchantCertificationId(id);
        return commandService.updateMerchantAward(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantAwardResponseDeleteAt>>> trashed(
            @PathVariable Integer id) {
        return commandService.trashedMerchantAward(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantAwardResponseDeleteAt>>> restore(
            @PathVariable Integer id) {
        return commandService.restoreMerchantAward(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deletePermanent(
            @PathVariable Integer id) {
        return commandService.deleteMerchantAwardPermanent(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAll() {
        return commandService.restoreAllMerchantAward()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllPermanent() {
        return commandService.deleteAllMerchantAwardPermanent()
                .map(ResponseEntity::ok);
    }
}