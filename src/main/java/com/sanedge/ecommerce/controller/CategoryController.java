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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.category.CreateCategoryRequest;
import com.sanedge.ecommerce.domain.requests.category.FindAllCategoryRequest;
import com.sanedge.ecommerce.domain.requests.category.MonthPriceIdRequest;
import com.sanedge.ecommerce.domain.requests.category.MonthPriceMerchantRequest;
import com.sanedge.ecommerce.domain.requests.category.MonthTotalPriceIdRequest;
import com.sanedge.ecommerce.domain.requests.category.MonthTotalPriceMerchantRequest;
import com.sanedge.ecommerce.domain.requests.category.MonthTotalPriceRequest;
import com.sanedge.ecommerce.domain.requests.category.UpdateCategoryRequest;
import com.sanedge.ecommerce.domain.requests.category.YearPriceIdRequest;
import com.sanedge.ecommerce.domain.requests.category.YearPriceMerchantRequest;
import com.sanedge.ecommerce.domain.requests.category.YearTotalPriceIdRequest;
import com.sanedge.ecommerce.domain.requests.category.YearTotalPriceMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.category.CategoriesMonthPriceResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesMonthlyTotalPriceResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesYearPriceResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesYearlyTotalPriceResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponseDeleteAt;
import com.sanedge.ecommerce.service.category.CategoryCommandService;
import com.sanedge.ecommerce.service.category.CategoryQueryService;
import com.sanedge.ecommerce.service.category.stats.price.CategoryPriceByIdService;
import com.sanedge.ecommerce.service.category.stats.price.CategoryPriceByMerchantService;
import com.sanedge.ecommerce.service.category.stats.price.CategoryPriceService;
import com.sanedge.ecommerce.service.category.stats.totalprice.CategoryTotalPriceByIdService;
import com.sanedge.ecommerce.service.category.stats.totalprice.CategoryTotalPriceByMerchantService;
import com.sanedge.ecommerce.service.category.stats.totalprice.CategoryTotalPriceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/category")
public class CategoryController {
    private final CategoryQueryService categoryQueryService;
    private final CategoryCommandService categoryCommandService;
    private final CategoryTotalPriceService categoryTotalPriceService;
    private final CategoryTotalPriceByMerchantService categoryTotalPriceByMerchantService;
    private final CategoryTotalPriceByIdService categoryTotalPriceByIdService;
    private final CategoryPriceService categoryPriceService;
    private final CategoryPriceByMerchantService categoryPriceByMerchantService;
    private final CategoryPriceByIdService categoryPriceByIdService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<CategoryResponse>>>> findAll(
            @ModelAttribute FindAllCategoryRequest req) {
        return categoryQueryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<CategoryResponseDeleteAt>>>> findByActive(
            @ModelAttribute FindAllCategoryRequest req) {
        return categoryQueryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<CategoryResponseDeleteAt>>>> findByTrashed(
            @ModelAttribute FindAllCategoryRequest req) {
        return categoryQueryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<CategoryResponse>>> findById(@PathVariable Integer id) {
        return categoryQueryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/monthly-total-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>>> findMonthTotalPrice(
            @ModelAttribute MonthTotalPriceRequest req) {
        return categoryTotalPriceService.findMonthlyTotalPrice(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/yearly-total-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>>> findYearTotalPrice(
            @RequestParam Integer year) {
        return categoryTotalPriceService.findYearlyTotalPrice(year)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/monthly-total-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>>> findMonthTotalPriceByMerchant(
            @ModelAttribute MonthTotalPriceMerchantRequest req) {
        return categoryTotalPriceByMerchantService.findMonthlyTotalPriceByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/yearly-total-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>>> findYearTotalPriceByMerchant(
            @ModelAttribute YearTotalPriceMerchantRequest req) {
        return categoryTotalPriceByMerchantService.findYearlyTotalPriceByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/mycategory/monthly-total-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>>> findMonthTotalPriceById(
            @ModelAttribute MonthTotalPriceIdRequest req) {
        return categoryTotalPriceByIdService.findMonthlyTotalPriceById(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/mycategory/yearly-total-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>>> findYearTotalPriceById(
            @ModelAttribute YearTotalPriceIdRequest req) {
        return categoryTotalPriceByIdService.findYearlyTotalPriceById(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/monthly-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesMonthPriceResponse>>>> findMonthPrice(
            @RequestParam Integer year) {
        return categoryPriceService.findMonthPrice(year)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/yearly-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesYearPriceResponse>>>> findYearPrice(
            @RequestParam Integer year) {
        return categoryPriceService.findYearPrice(year)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/monthly-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesMonthPriceResponse>>>> findMonthPriceByMerchant(
            @ModelAttribute MonthPriceMerchantRequest req) {
        return categoryPriceByMerchantService.findMonthPriceByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/yearly-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesYearPriceResponse>>>> findYearPriceByMerchant(
            @ModelAttribute YearPriceMerchantRequest req) {
        return categoryPriceByMerchantService.findYearPriceByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/mycategory/monthly-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesMonthPriceResponse>>>> findMonthPriceById(
            @ModelAttribute MonthPriceIdRequest req) {
        return categoryPriceByIdService.findMonthPriceById(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/mycategory/yearly-pricing")
    public Mono<ResponseEntity<ApiResponse<List<CategoriesYearPriceResponse>>>> findYearPriceById(
            @ModelAttribute YearPriceIdRequest req) {
        return categoryPriceByIdService.findYearPriceById(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<ApiResponse<CategoryResponse>>> createCategory(
            @Valid @ModelAttribute CreateCategoryRequest req) {
        return categoryCommandService.createCategory(req)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<ApiResponse<CategoryResponse>>> updateCategory(
            @PathVariable Integer id,
            @Valid @ModelAttribute UpdateCategoryRequest req) {
        req.setCategoryId(id);
        return categoryCommandService.updateCategory(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<CategoryResponseDeleteAt>>> trashedCategory(@PathVariable Integer id) {
        return categoryCommandService.trashedCategory(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<CategoryResponseDeleteAt>>> restoreCategory(@PathVariable Integer id) {
        return categoryCommandService.restoreCategory(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteCategoryPermanent(@PathVariable Integer id) {
        return categoryCommandService.deleteCategoryPermanent(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAllCategories() {
        return categoryCommandService.restoreAllCategories()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllCategoriesPermanent() {
        return categoryCommandService.deleteAllCategoriesPermanent()
                .map(ResponseEntity::ok);
    }
}