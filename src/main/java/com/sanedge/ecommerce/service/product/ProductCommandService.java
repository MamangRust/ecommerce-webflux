package com.sanedge.ecommerce.service.product;

import com.sanedge.ecommerce.domain.requests.product.CreateProductRequest;
import com.sanedge.ecommerce.domain.requests.product.UpdateProductRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.product.ProductResponse;
import com.sanedge.ecommerce.domain.responses.product.ProductResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface ProductCommandService {
    Mono<ApiResponse<ProductResponse>> createProduct(CreateProductRequest req);

    Mono<ApiResponse<ProductResponse>> updateProduct(UpdateProductRequest req);

    Mono<ApiResponse<ProductResponseDeleteAt>> trashedProduct(Integer productId);

    Mono<ApiResponse<ProductResponseDeleteAt>> restoreProduct(Integer productId);

    Mono<ApiResponse<Boolean>> deleteProductPermanent(Integer productId);

    Mono<ApiResponse<Boolean>> restoreAllProducts();

    Mono<ApiResponse<Boolean>> deleteAllProductsPermanent();
}