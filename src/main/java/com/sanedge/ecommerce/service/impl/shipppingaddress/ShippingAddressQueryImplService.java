package com.sanedge.ecommerce.service.impl.shipppingaddress;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.shipping.FindAllShippingAddress;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.shipping.ShippingAddressResponse;
import com.sanedge.ecommerce.domain.responses.shipping.ShippingAddressResponseDeleteAt;
import com.sanedge.ecommerce.repository.shippingaddress.ShippingAddressQueryRepository;
import com.sanedge.ecommerce.service.shippingaddres.ShippingAddressQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class ShippingAddressQueryImplService implements ShippingAddressQueryService {

    private final ShippingAddressQueryRepository shippingAddressQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<ShippingAddressResponse>>> findAll(FindAllShippingAddress req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching all shipping addresses | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<ShippingAddressResponse>> addressesMono = shippingAddressQueryRepository
                .findShippingAddresses(keyword, pageSize, offset)
                .map(ShippingAddressResponse::from)
                .collectList();

        Mono<Long> countMono = shippingAddressQueryRepository.countAllShippingAddresses(keyword);

        return Mono.zip(addressesMono, countMono)
                .map(tuple -> {
                    List<ShippingAddressResponse> addresses = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("✅ Found {} shipping addresses", addresses.size());

                    return ApiResponsePagination.<List<ShippingAddressResponse>>builder()
                            .status("success")
                            .message("Shipping addresses retrieved successfully")
                            .data(addresses)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve shipping addresses", e);
                    return Mono.just(ApiResponsePagination.<List<ShippingAddressResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve shipping addresses")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<ShippingAddressResponseDeleteAt>>> findByActive(FindAllShippingAddress req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching active shipping addresses | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<ShippingAddressResponseDeleteAt>> addressesMono = shippingAddressQueryRepository
                .findActiveShippingAddresses(keyword, pageSize, offset)
                .map(ShippingAddressResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = shippingAddressQueryRepository.countActiveShippingAddresses(keyword);

        return Mono.zip(addressesMono, countMono)
                .map(tuple -> {
                    List<ShippingAddressResponseDeleteAt> addresses = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("✅ Found {} active shipping addresses", addresses.size());

                    return ApiResponsePagination.<List<ShippingAddressResponseDeleteAt>>builder()
                            .status("success")
                            .message("Active shipping addresses retrieved successfully")
                            .data(addresses)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve active shipping addresses", e);
                    return Mono.just(ApiResponsePagination.<List<ShippingAddressResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to retrieve active shipping addresses")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<ShippingAddressResponseDeleteAt>>> findByTrashed(FindAllShippingAddress req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Searching trashed shipping addresses | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<ShippingAddressResponseDeleteAt>> addressesMono = shippingAddressQueryRepository
                .findTrashedShippingAddresses(keyword, pageSize, offset)
                .map(ShippingAddressResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = shippingAddressQueryRepository.countTrashedShippingAddresses(keyword);

        return Mono.zip(addressesMono, countMono)
                .map(tuple -> {
                    List<ShippingAddressResponseDeleteAt> addresses = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("🗑️ Found {} trashed shipping addresses", addresses.size());

                    return ApiResponsePagination.<List<ShippingAddressResponseDeleteAt>>builder()
                            .status("success")
                            .message("Trashed shipping addresses retrieved successfully")
                            .data(addresses)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve trashed shipping addresses", e);
                    return Mono.just(ApiResponsePagination.<List<ShippingAddressResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to retrieve trashed shipping addresses")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ShippingAddressResponse>> findById(Integer shippingId) {
        log.info("🔍 Finding shipping address by id={}", shippingId);

        return shippingAddressQueryRepository.findById(shippingId.longValue())
                .map(address -> ApiResponse.<ShippingAddressResponse>builder()
                        .status("success")
                        .message("Shipping address retrieved successfully")
                        .data(ShippingAddressResponse.from(address))
                        .build())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Shipping address not found with id={}", shippingId);
                    return Mono.just(ApiResponse.<ShippingAddressResponse>builder()
                            .status("error")
                            .message("Shipping address not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch shipping address by id={}", shippingId, e);
                    return Mono.just(ApiResponse.<ShippingAddressResponse>builder()
                            .status("error")
                            .message("Failed to fetch shipping address")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<ShippingAddressResponse>> findByOrder(Integer orderId) {
        log.info("🔍 Finding shipping address by order_id={}", orderId);

        return shippingAddressQueryRepository.findByOrderId(orderId)
                .map(address -> ApiResponse.<ShippingAddressResponse>builder()
                        .status("success")
                        .message("Shipping address retrieved successfully")
                        .data(ShippingAddressResponse.from(address))
                        .build())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Shipping address not found for order_id={}", orderId);
                    return Mono.just(ApiResponse.<ShippingAddressResponse>builder()
                            .status("error")
                            .message("Shipping address not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch shipping address by order_id={}", orderId, e);
                    return Mono.just(ApiResponse.<ShippingAddressResponse>builder()
                            .status("error")
                            .message("Failed to fetch shipping address by order")
                            .data(null)
                            .build());
                });
    }
}