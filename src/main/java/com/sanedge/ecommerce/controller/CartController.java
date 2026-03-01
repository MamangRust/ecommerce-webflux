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

import com.sanedge.ecommerce.domain.requests.cart.CreateCartRequest;
import com.sanedge.ecommerce.domain.requests.cart.DeleteCartRequest;
import com.sanedge.ecommerce.domain.requests.cart.FindAllCartsRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.cart.CartResponse;
import com.sanedge.ecommerce.service.CartService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<CartResponse>>>> findAll(
            @ModelAttribute FindAllCartsRequest req) {
        return cartService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<CartResponse>>> createCart(@Valid @RequestBody CreateCartRequest req) {
        return cartService.createCart(req)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteCart(@PathVariable Long id) {
        return cartService.deletePermanent(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/delete-all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllCarts(@Valid @RequestBody DeleteCartRequest req) {
        return cartService.deleteAllPermanently(req)
                .map(ResponseEntity::ok);
    }
}