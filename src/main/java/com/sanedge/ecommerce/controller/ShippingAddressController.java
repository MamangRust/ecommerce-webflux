package com.sanedge.ecommerce.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.shipping.FindAllShippingAddress;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.shipping.ShippingAddressResponse;
import com.sanedge.ecommerce.domain.responses.shipping.ShippingAddressResponseDeleteAt;
import com.sanedge.ecommerce.service.shippingaddres.ShippingAddressCommand;
import com.sanedge.ecommerce.service.shippingaddres.ShippingAddressQueryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shipping-address")
public class ShippingAddressController {

    private final ShippingAddressQueryService shippingQueryService;
    private final ShippingAddressCommand shippingCommandService;

    @GetMapping("")
    public Mono<ResponseEntity<ApiResponsePagination<List<ShippingAddressResponse>>>> findAll(
            @Valid FindAllShippingAddress req) {
        return shippingQueryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<ShippingAddressResponseDeleteAt>>>> findByActive(
            @Valid FindAllShippingAddress req) {
        return shippingQueryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<ShippingAddressResponseDeleteAt>>>> findByTrashed(
            @Valid FindAllShippingAddress req) {
        return shippingQueryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{shippingId}")
    public Mono<ResponseEntity<ApiResponse<ShippingAddressResponse>>> findById(@PathVariable Integer shippingId) {
        return shippingQueryService.findById(shippingId)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/order/{orderId}")
    public Mono<ResponseEntity<ApiResponse<ShippingAddressResponse>>> findByOrder(@PathVariable Integer orderId) {
        return shippingQueryService.findByOrder(orderId)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{shippingId}")
    public Mono<ResponseEntity<ApiResponse<ShippingAddressResponseDeleteAt>>> trash(@PathVariable Integer shippingId) {
        return shippingCommandService.trash(shippingId)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{shippingId}")
    public Mono<ResponseEntity<ApiResponse<ShippingAddressResponseDeleteAt>>> restore(@PathVariable Integer shippingId) {
        return shippingCommandService.restore(shippingId)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{shippingId}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deletePermanent(@PathVariable Integer shippingId) {
        return shippingCommandService.deletePermanently(shippingId)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAll() {
        return shippingCommandService.restoreAll()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllPermanent() {
        return shippingCommandService.deleteAllPermanent()
                .map(ResponseEntity::ok);
    }
}