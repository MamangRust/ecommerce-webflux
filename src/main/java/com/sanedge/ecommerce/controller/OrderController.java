package com.sanedge.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sanedge.ecommerce.domain.requests.order.CreateOrderRequest;
import com.sanedge.ecommerce.domain.requests.order.FindAllOrderByMerchantRequest;
import com.sanedge.ecommerce.domain.requests.order.FindAllOrderRequest;
import com.sanedge.ecommerce.domain.requests.order.MonthOrderMerchantRequest;
import com.sanedge.ecommerce.domain.requests.order.MonthTotalRevenue;
import com.sanedge.ecommerce.domain.requests.order.MonthTotalRevenueMerchantRequest;
import com.sanedge.ecommerce.domain.requests.order.UpdateOrderRequest;
import com.sanedge.ecommerce.domain.requests.order.YearOrderMerchantRequest;
import com.sanedge.ecommerce.domain.requests.order.YearTotalRevenueMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.order.OrderMonthlyResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderMonthlyTotalRevenueResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderRelationResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponseDeleteAt;
import com.sanedge.ecommerce.domain.responses.order.OrderYearlyResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderYearlyTotalRevenueResponse;
import com.sanedge.ecommerce.service.order.OrderCommandService;
import com.sanedge.ecommerce.service.order.OrderQueryService;
import com.sanedge.ecommerce.service.order.stats.OrderSoldoutService;
import com.sanedge.ecommerce.service.order.stats.OrderTotalRevenueService;
import com.sanedge.ecommerce.service.order.statsbymerchant.OrderSoldOutByMerchantService;
import com.sanedge.ecommerce.service.order.statsbymerchant.OrderTotalRevenueByMerchantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/order")
public class OrderController {

    private final OrderQueryService orderQueryService;
    private final OrderCommandService orderCommandService;
    private final OrderSoldoutService orderSoldoutService;
    private final OrderTotalRevenueService orderTotalRevenueService;
    private final OrderSoldOutByMerchantService orderSoldOutByMerchantService;
    private final OrderTotalRevenueByMerchantService orderTotalRevenueByMerchantService;

    @GetMapping
    public Mono<ResponseEntity<ApiResponsePagination<List<OrderResponse>>>> findAll(
            @ModelAttribute FindAllOrderRequest req) {
        return orderQueryService.findAll(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<OrderResponse>>> findById(@PathVariable Integer id) {
        return orderQueryService.findById(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/relation/{id}")
    public Mono<ResponseEntity<ApiResponse<OrderRelationResponse>>> findByOrderId(@PathVariable Integer id) {
        return orderQueryService.findOrderRelation(id)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/active")
    public Mono<ResponseEntity<ApiResponsePagination<List<OrderResponseDeleteAt>>>> findByActive(
            @ModelAttribute FindAllOrderRequest req) {
        return orderQueryService.findByActive(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/trashed")
    public Mono<ResponseEntity<ApiResponsePagination<List<OrderResponseDeleteAt>>>> findByTrashed(
            @ModelAttribute FindAllOrderRequest req) {
        return orderQueryService.findByTrashed(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/{merchant_id}")
    public Mono<ResponseEntity<ApiResponsePagination<List<OrderResponse>>>> findByMerchant(
            @PathVariable Integer merchant_id,
            @ModelAttribute FindAllOrderByMerchantRequest req) {
        req.setMerchantId(merchant_id);

        return orderQueryService.findByMerchantId(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/monthly-revenue")
    public Mono<ResponseEntity<ApiResponse<List<OrderMonthlyResponse>>>> findMonthlyRevenue(
            @RequestParam Integer yearMonth) {
        return orderSoldoutService.findMonthlyOrders(yearMonth)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/yearly-revenue")
    public Mono<ResponseEntity<ApiResponse<List<OrderYearlyResponse>>>> findYearlyRevenue(
            @RequestParam Integer year) {
        return orderSoldoutService.findYearlyOrders(year)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/monthly-total-revenue")
    public Mono<ResponseEntity<ApiResponse<List<OrderMonthlyTotalRevenueResponse>>>> findMonthlyTotalRevenue(
            @ModelAttribute MonthTotalRevenue req) {
        return orderTotalRevenueService.findMonthlyStats(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/yearly-total-revenue")
    public Mono<ResponseEntity<ApiResponse<List<OrderYearlyTotalRevenueResponse>>>> findYearlyTotalRevenue(
            @RequestParam Integer year) {
        return orderTotalRevenueService.findYearlyStats(year)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/monthly-revenue")
    public Mono<ResponseEntity<ApiResponse<List<OrderMonthlyResponse>>>> findMonthlyRevenueByMerchant(
            @ModelAttribute MonthOrderMerchantRequest req) {
        return orderSoldOutByMerchantService.findMonthlyOrdersByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/yearly-revenue")
    public Mono<ResponseEntity<ApiResponse<List<OrderYearlyResponse>>>> findYearlyRevenueByMerchant(
            @ModelAttribute YearOrderMerchantRequest req) {
        return orderSoldOutByMerchantService.findYearlyOrdersByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/monthly-total-revenue")
    public Mono<ResponseEntity<ApiResponse<List<OrderMonthlyTotalRevenueResponse>>>> findMonthlyTotalRevenueByMerchant(
            @ModelAttribute MonthTotalRevenueMerchantRequest req) {
        return orderTotalRevenueByMerchantService.findMonthlyStatsByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @GetMapping("/merchant/yearly-total-revenue")
    public Mono<ResponseEntity<ApiResponse<List<OrderYearlyTotalRevenueResponse>>>> findYearlyTotalRevenueByMerchant(
            @ModelAttribute YearTotalRevenueMerchantRequest req) {
        return orderTotalRevenueByMerchantService.findYearlyStatsByMerchant(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/create")
    public Mono<ResponseEntity<ApiResponse<OrderResponse>>> create(@Valid @RequestBody CreateOrderRequest req) {
        return orderCommandService.create(req)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @PostMapping("/update/{id}")
    public Mono<ResponseEntity<ApiResponse<OrderResponse>>> update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateOrderRequest req) {
        req.setOrderId(id);
        return orderCommandService.update(req)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/trashed/{id}")
    public Mono<ResponseEntity<ApiResponse<OrderResponseDeleteAt>>> trashedOrder(@PathVariable Integer id) {
        return orderCommandService.trash(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/{id}")
    public Mono<ResponseEntity<ApiResponse<OrderResponseDeleteAt>>> restoreOrder(@PathVariable Integer id) {
        return orderCommandService.restore(id)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/permanent/{id}")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteOrderPermanent(@PathVariable Integer id) {
        return orderCommandService.delete(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/restore/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> restoreAllOrders() {
        return orderCommandService.restoreAll()
                .map(ResponseEntity::ok);
    }

    @PostMapping("/permanent/all")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> deleteAllOrdersPermanent() {
        return orderCommandService.deleteAll()
                .map(ResponseEntity::ok);
    }
}