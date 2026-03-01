package com.sanedge.ecommerce.service.impl.cart;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.cart.CreateCartRequest;
import com.sanedge.ecommerce.domain.requests.cart.DeleteCartRequest;
import com.sanedge.ecommerce.domain.requests.cart.FindAllCartsRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.cart.CartResponse;
import com.sanedge.ecommerce.models.Cart;
import com.sanedge.ecommerce.repository.cart.CartCommandRepository;
import com.sanedge.ecommerce.repository.cart.CartQueryRepository;
import com.sanedge.ecommerce.service.CartService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class CartImplService implements CartService {

    private final CartQueryRepository cartQueryRepository;
    private final CartCommandRepository cartCommandRepository;

    @Override
    public Mono<ApiResponsePagination<List<CartResponse>>> findAll(FindAllCartsRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String search = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("📥 Fetching carts for userId={} | search='{}' | page={} | pageSize={}",
                req.getUserId(), search, page + 1, pageSize);

        Mono<List<CartResponse>> cartsMono = cartQueryRepository
                .findCartsByUser(req.getUserId(), search, pageSize, offset)
                .map(CartResponse::from)
                .collectList();

        Mono<Long> countMono = cartQueryRepository.countCartsByUser(req.getUserId(), search);

        return Mono.zip(cartsMono, countMono)
                .map(tuple -> {
                    List<CartResponse> data = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} carts", data.size());

                    return ApiResponsePagination.<List<CartResponse>>builder()
                            .status("success")
                            .message("Cart data fetched successfully")
                            .data(data)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed fetching carts for userId={}", req.getUserId(), e);
                    return Mono.just(ApiResponsePagination.<List<CartResponse>>builder()
                            .status("error")
                            .message("Failed to fetch carts")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<CartResponse>> createCart(CreateCartRequest req) {
        log.info("➕ Creating new cart for userId={} | productId={} | quantity={}",
                req.getUserId(), req.getProductId(), req.getQuantity());

        Cart cart = new Cart();
        cart.setUserId(req.getUserId());
        cart.setProductId(req.getProductId());
        cart.setQuantity(req.getQuantity());
        cart.setCreatedAt(LocalDateTime.now());

        return cartCommandRepository.save(cart)
                .map(savedCart -> ApiResponse.<CartResponse>builder()
                        .status("success")
                        .message("Cart created successfully")
                        .data(CartResponse.from(savedCart))
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to create cart for userId={} | productId={}", req.getUserId(), req.getProductId(), e);
                    return Mono.just(ApiResponse.<CartResponse>builder()
                            .status("error")
                            .message("Failed to create cart")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deletePermanent(Long cartId) {
        log.info("🗑️ Deleting cart with id={}", cartId);

        return cartCommandRepository.deleteCartById(cartId)
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("Cart deleted permanently")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete cart with id={}", cartId, e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete cart")
                            .data(false)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<Boolean>> deleteAllPermanently(DeleteCartRequest req) {
        log.info("🗑️ Deleting carts with ids={}", req.getCartIds());

        List<Long> ids = req.getCartIds().stream()
                .map(Integer::longValue)
                .toList();

        return cartCommandRepository.deleteCartsByIds(ids)
                .then(Mono.just(ApiResponse.<Boolean>builder()
                        .status("success")
                        .message("Carts deleted permanently")
                        .data(true)
                        .build()))
                .onErrorResume(e -> {
                    log.error("💥 Failed to delete carts ids={}", req.getCartIds(), e);
                    return Mono.just(ApiResponse.<Boolean>builder()
                            .status("error")
                            .message("Failed to delete carts")
                            .data(false)
                            .build());
                });
    }
}