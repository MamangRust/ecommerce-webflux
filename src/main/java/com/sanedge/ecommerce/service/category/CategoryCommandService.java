package com.sanedge.ecommerce.service.category;

import com.sanedge.ecommerce.domain.requests.category.CreateCategoryRequest;
import com.sanedge.ecommerce.domain.requests.category.UpdateCategoryRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponseDeleteAt;

import reactor.core.publisher.Mono;

public interface CategoryCommandService {
    Mono<ApiResponse<CategoryResponse>> createCategory(CreateCategoryRequest req);

    Mono<ApiResponse<CategoryResponse>> updateCategory(UpdateCategoryRequest req);

    Mono<ApiResponse<CategoryResponseDeleteAt>> trashedCategory(Integer categoryId);

    Mono<ApiResponse<CategoryResponseDeleteAt>> restoreCategory(Integer categoryId);

    Mono<ApiResponse<Boolean>> deleteCategoryPermanent(Integer categoryId);

    Mono<ApiResponse<Boolean>> restoreAllCategories();

    Mono<ApiResponse<Boolean>> deleteAllCategoriesPermanent();
}