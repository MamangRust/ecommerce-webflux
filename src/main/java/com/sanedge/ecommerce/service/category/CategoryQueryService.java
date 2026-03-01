
package com.sanedge.ecommerce.service.category;

import java.util.List;

import com.sanedge.ecommerce.domain.requests.category.FindAllCategoryRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponseDeleteAt;

import reactor.core.publisher.Mono;

public interface CategoryQueryService {
    Mono<ApiResponsePagination<List<CategoryResponse>>> findAll(FindAllCategoryRequest req);

    Mono<ApiResponsePagination<List<CategoryResponseDeleteAt>>> findByActive(FindAllCategoryRequest req);

    Mono<ApiResponsePagination<List<CategoryResponseDeleteAt>>> findByTrashed(FindAllCategoryRequest req);

    Mono<ApiResponse<CategoryResponse>> findById(Integer categoryId);
}