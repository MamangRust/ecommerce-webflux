package com.sanedge.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.product.CreateProductRequest;
import com.sanedge.ecommerce.domain.requests.product.FindAllProductByCategoryRequest;
import com.sanedge.ecommerce.domain.requests.product.FindAllProductByMerchantRequest;
import com.sanedge.ecommerce.domain.requests.product.FindAllProductRequest;
import com.sanedge.ecommerce.domain.requests.product.UpdateProductRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.product.ProductResponse;
import com.sanedge.ecommerce.domain.responses.product.ProductResponseDeleteAt;
import com.sanedge.ecommerce.service.product.ProductCommandService;
import com.sanedge.ecommerce.service.product.ProductQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/product")
public class ProductController {
    private final ProductQueryService queryService;
    private final ProductCommandService commandService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<ProductResponse>>>> findAll(
            @ModelAttribute FindAllProductRequest req) {
        return queryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<ProductResponse>>> findById(@PathVariable Long id) {
        return queryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/{merchant_id}")
    public Mono<ResponseEntity<ApiResponsePagination<List<ProductResponse>>>> findByMerchant(
            @PathVariable("merchant_id") Integer merchantId,
            @ModelAttribute FindAllProductByMerchantRequest req) {
        // Asumsi req.setMerchantId dilakukan di service atau query handler,
        // jika tidak, tambahkan di sini: req.setMerchantId(merchantId);
        return queryService.findByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/category/{category_name}")
    public Mono<ResponseEntity<ApiResponsePagination<List<ProductResponse>>>> findByCategory(
            @PathVariable("category_name") String categoryName,
            @ModelAttribute FindAllProductByCategoryRequest req) {
        // Asumsi req.setCategoryName dilakukan di service atau query handler
        return queryService.findByCategoryName(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<ProductResponseDeleteAt>>>> findActive(
            @ModelAttribute FindAllProductRequest req) {
        return queryService.findActiveProducts(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<ProductResponseDeleteAt>>>> findTrashed(
            @ModelAttribute FindAllProductRequest req) {
        return queryService.findTrashedProducts(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<ApiResponse<ProductResponse>>> createProduct(
            @Valid @ModelAttribute CreateProductRequest req) {
        return commandService.createProduct(req)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<ApiResponse<ProductResponse>>> updateProduct(
            @PathVariable Integer id,
            @Valid @ModelAttribute UpdateProductRequest req) {
        req.setProductId(id);
        return commandService.updateProduct(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<ProductResponseDeleteAt>>> trashedProduct(@PathVariable Integer id) {
        return commandService.trashedProduct(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<ProductResponseDeleteAt>>> restoreProduct(@PathVariable Integer id) {
        return commandService.restoreProduct(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteProductPermanent(@PathVariable Integer id) {
        return commandService.deleteProductPermanent(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAllProducts() {
        return commandService.restoreAllProducts()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllProductsPermanent() {
        return commandService.deleteAllProductsPermanent()
                .map(ResponseEntity::ok);
    }
}