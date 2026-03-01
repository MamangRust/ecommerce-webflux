package com.sanedge.ecommerce.service.product;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.product.FindAllProductByCategoryRequest;
import com.sanedge.ecommerce.domain.requests.product.FindAllProductByMerchantRequest;
import com.sanedge.ecommerce.domain.requests.product.FindAllProductRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.product.ProductResponse;
import com.sanedge.ecommerce.domain.responses.product.ProductResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface ProductQueryService {
    Mono<ApiResponsePagination<List<ProductResponse>>> findAll(FindAllProductRequest req);

    Mono<ApiResponsePagination<List<ProductResponseDeleteAt>>> findActiveProducts(FindAllProductRequest req);

    Mono<ApiResponsePagination<List<ProductResponseDeleteAt>>> findTrashedProducts(FindAllProductRequest req);

    Mono<ApiResponsePagination<List<ProductResponse>>> findByMerchant(FindAllProductByMerchantRequest req);

    Mono<ApiResponsePagination<List<ProductResponse>>> findByCategoryName(FindAllProductByCategoryRequest req);

    Mono<ApiResponse<ProductResponse>> findById(Long productId);
}