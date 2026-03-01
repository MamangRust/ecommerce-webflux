package com.sanedge.ecommerce.service.impl.order;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.order.FindAllOrderByMerchantRequest;
import com.sanedge.ecommerce.domain.requests.order.FindAllOrderRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.order.OrderRelationResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponseDeleteAt;
import com.sanedge.ecommerce.repository.order.OrderQueryRepository;
import com.sanedge.ecommerce.service.order.OrderQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderQueryImplService implements OrderQueryService {

    private final OrderQueryRepository orderQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<OrderResponse>>> findAll(FindAllOrderRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching all orders | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<OrderResponse>> ordersMono = orderQueryRepository
                .findOrders(keyword, pageSize, offset)
                .map(OrderResponse::from)
                .collectList();

        Mono<Long> countMono = orderQueryRepository.countOrders(keyword);

        return Mono.zip(ordersMono, countMono)
                .map(tuple -> {
                    List<OrderResponse> orders = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} orders", orders.size());

                    return ApiResponsePagination.<List<OrderResponse>>builder()
                            .status("success")
                            .message("Orders retrieved successfully")
                            .data(orders)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch orders", e);
                    return Mono.just(ApiResponsePagination.<List<OrderResponse>>builder()
                            .status("error")
                            .message("Failed to fetch orders")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<OrderResponseDeleteAt>>> findByActive(FindAllOrderRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching active orders | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<OrderResponseDeleteAt>> ordersMono = orderQueryRepository
                .findActiveOrders(keyword, pageSize, offset)
                .map(OrderResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = orderQueryRepository.countActiveOrders(keyword);

        return Mono.zip(ordersMono, countMono)
                .map(tuple -> {
                    List<OrderResponseDeleteAt> orders = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} active orders", orders.size());

                    return ApiResponsePagination.<List<OrderResponseDeleteAt>>builder()
                            .status("success")
                            .message("Active orders retrieved successfully")
                            .data(orders)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch active orders", e);
                    return Mono.just(ApiResponsePagination.<List<OrderResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch active orders")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<OrderResponseDeleteAt>>> findByTrashed(FindAllOrderRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Searching trashed orders | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<OrderResponseDeleteAt>> ordersMono = orderQueryRepository
                .findTrashedOrders(keyword, pageSize, offset)
                .map(OrderResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = orderQueryRepository.countTrashedOrders(keyword);

        return Mono.zip(ordersMono, countMono)
                .map(tuple -> {
                    List<OrderResponseDeleteAt> orders = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("🗑️ Found {} trashed orders", orders.size());

                    return ApiResponsePagination.<List<OrderResponseDeleteAt>>builder()
                            .status("success")
                            .message("Trashed orders retrieved successfully")
                            .data(orders)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch trashed orders", e);
                    return Mono.just(ApiResponsePagination.<List<OrderResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch trashed orders")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<OrderResponse>>> findByMerchantId(FindAllOrderByMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching orders by merchantId={} | Page: {}, Size: {}, Search: {}", req.getMerchantId(),
                page + 1, pageSize, keyword == null ? "None" : keyword);

        Mono<List<OrderResponse>> ordersMono = orderQueryRepository
                .findOrdersByMerchant(keyword, req.getMerchantId().longValue(), pageSize, offset)
                .map(OrderResponse::from)
                .collectList();

        Mono<Long> countMono = orderQueryRepository.countOrdersByMerchant(keyword, req.getMerchantId().longValue());

        return Mono.zip(ordersMono, countMono)
                .map(tuple -> {
                    List<OrderResponse> orders = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} orders for merchantId={}", orders.size(), req.getMerchantId());

                    return ApiResponsePagination.<List<OrderResponse>>builder()
                            .status("success")
                            .message("Orders retrieved successfully")
                            .data(orders)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch orders for merchantId={}", req.getMerchantId(), e);
                    return Mono.just(ApiResponsePagination.<List<OrderResponse>>builder()
                            .status("error")
                            .message("Failed to fetch orders for merchant")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<OrderResponse>> findById(Integer id) {
        log.info("🔍 Finding order by id={}", id);

        return orderQueryRepository.findOrderById(id.longValue())
                .map(order -> ApiResponse.<OrderResponse>builder()
                        .status("success")
                        .message("Order retrieved successfully")
                        .data(OrderResponse.from(order))
                        .build())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Order not found with id={}", id);
                    return Mono.just(ApiResponse.<OrderResponse>builder()
                            .status("error")
                            .message("Order not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch order by id={}", id, e);
                    return Mono.just(ApiResponse.<OrderResponse>builder()
                            .status("error")
                            .message("Failed to fetch order")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<OrderRelationResponse>> findOrderRelation(Integer id) {
        log.info("🔍 Finding order relation by id={}", id);

        return orderQueryRepository.findOrderRelations(id.longValue())
                .map(orderRelation -> {
                    OrderRelationResponse response = OrderRelationResponse.from(orderRelation);
                    return ApiResponse.<OrderRelationResponse>builder()
                            .status("success")
                            .message("Order relation retrieved successfully")
                            .data(response)
                            .build();
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Order relation not found with id={}", id);
                    return Mono.just(ApiResponse.<OrderRelationResponse>builder()
                            .status("error")
                            .message("Order relation not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch order relation by id={}", id, e);
                    return Mono.just(ApiResponse.<OrderRelationResponse>builder()
                            .status("error")
                            .message("Failed to fetch order relation")
                            .data(null)
                            .build());
                });
    }
}