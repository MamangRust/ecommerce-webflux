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
import com.sanedge.ecommerce.domain.requests.merchantpolicy.CreateMerchantPolicyRequest;
import com.sanedge.ecommerce.domain.requests.merchantpolicy.UpdateMerchantPolicyRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponse;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponseDeleteAt;
import com.sanedge.ecommerce.service.merchantpolicy.MerchantPolicyCommandService;
import com.sanedge.ecommerce.service.merchantpolicy.MerchantPolicyQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/merchant-policy")
public class MerchantPolicyController {

    private final MerchantPolicyQueryService queryService;
    private final MerchantPolicyCommandService commandService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantPoliciesResponse>>>> findAll(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantPoliciesResponse>>> findById(@PathVariable Integer id) {
        return queryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantPoliciesResponseDeleteAt>>>> findByActive(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<MerchantPoliciesResponseDeleteAt>>>> findByTrashed(
            @ModelAttribute FindAllMerchantRequest req) {
        return queryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<MerchantPoliciesResponse>>> create(
            @Valid @RequestBody CreateMerchantPolicyRequest request) {
        return commandService.create(request)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/update/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantPoliciesResponse>>> update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateMerchantPolicyRequest request) {
        request.setMerchantPolicyId(id);
        return commandService.update(request)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantPoliciesResponseDeleteAt>>> trashed(@PathVariable Integer id) {
        return commandService.trash(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<MerchantPoliciesResponseDeleteAt>>> restore(@PathVariable Integer id) {
        return commandService.restore(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deletePermanent(@PathVariable Integer id) {
        return commandService.delete(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAll() {
        return commandService.restoreAll()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllPermanent() {
        return commandService.deleteAll()
                .map(ResponseEntity::ok);
    }
}