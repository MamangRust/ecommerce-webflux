package com.sanedge.ecommerce.service;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.cart.CreateCartRequest;
import com.sanedge.ecommerce.domain.requests.cart.DeleteCartRequest;
import com.sanedge.ecommerce.domain.requests.cart.FindAllCartsRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.cart.CartResponse;
import reactor.core.publisher.Mono;

public interface CartService {
    Mono<ApiResponsePagination<List<CartResponse>>> findAll(FindAllCartsRequest req);

    Mono<ApiResponse<CartResponse>> createCart(CreateCartRequest req);

    Mono<ApiResponse<Boolean>> deletePermanent(Long cartId);

    Mono<ApiResponse<Boolean>> deleteAllPermanently(DeleteCartRequest req);
}