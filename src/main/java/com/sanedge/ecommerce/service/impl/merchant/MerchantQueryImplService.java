package com.sanedge.ecommerce.service.impl.merchant;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponse;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponseDeleteAt;
import com.sanedge.ecommerce.repository.merchant.MerchantQueryRepository;
import com.sanedge.ecommerce.service.merchant.MerchantQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantQueryImplService implements MerchantQueryService {

    private final MerchantQueryRepository merchantQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<MerchantResponse>>> findAll(FindAllMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Fetching merchants | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<MerchantResponse>> merchantsMono = merchantQueryRepository
                .findAllMerchants(keyword, pageSize, offset)
                .map(MerchantResponse::from)
                .collectList();

        Mono<Long> countMono = merchantQueryRepository.countAllMerchants(keyword);

        return Mono.zip(merchantsMono, countMono)
                .map(tuple -> {
                    List<MerchantResponse> merchants = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} merchants", merchants.size());

                    return ApiResponsePagination.<List<MerchantResponse>>builder()
                            .status("success")
                            .message("Merchants retrieved successfully")
                            .data(merchants)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch merchants", e);
                    return Mono.just(ApiResponsePagination.<List<MerchantResponse>>builder()
                            .status("error")
                            .message("Failed to fetch merchants")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByActive(FindAllMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Fetching active merchants | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<MerchantResponseDeleteAt>> merchantsMono = merchantQueryRepository
                .findActiveMerchants(keyword, pageSize, offset)
                .map(MerchantResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = merchantQueryRepository.countActiveMerchants(keyword);

        return Mono.zip(merchantsMono, countMono)
                .map(tuple -> {
                    List<MerchantResponseDeleteAt> merchants = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} active merchants", merchants.size());

                    return ApiResponsePagination.<List<MerchantResponseDeleteAt>>builder()
                            .status("success")
                            .message("Active merchants retrieved successfully")
                            .data(merchants)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch active merchants", e);
                    return Mono.just(ApiResponsePagination.<List<MerchantResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch active merchants")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByTrashed(FindAllMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Fetching trashed merchants | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<MerchantResponseDeleteAt>> merchantsMono = merchantQueryRepository
                .findTrashedMerchants(keyword, pageSize, offset)
                .map(MerchantResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = merchantQueryRepository.countTrashedMerchants(keyword);

        return Mono.zip(merchantsMono, countMono)
                .map(tuple -> {
                    List<MerchantResponseDeleteAt> merchants = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("🗑️ Found {} trashed merchants", merchants.size());

                    return ApiResponsePagination.<List<MerchantResponseDeleteAt>>builder()
                            .status("success")
                            .message("Trashed merchants retrieved successfully")
                            .data(merchants)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch trashed merchants", e);
                    return Mono.just(ApiResponsePagination.<List<MerchantResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch trashed merchants")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantResponse>> findById(Integer merchantId) {
        log.info("🔍 Fetching merchant by ID: {}", merchantId);

        return merchantQueryRepository.findMerchantById(merchantId.longValue())
                .map(merchant -> ApiResponse.<MerchantResponse>builder()
                        .status("success")
                        .message("Merchant retrieved successfully")
                        .data(MerchantResponse.from(merchant))
                        .build())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Merchant not found with ID: {}", merchantId);
                    return Mono.just(ApiResponse.<MerchantResponse>builder()
                            .status("error")
                            .message("Merchant not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch merchant by ID: {}", merchantId, e);
                    return Mono.just(ApiResponse.<MerchantResponse>builder()
                            .status("error")
                            .message("Failed to fetch merchant")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantResponse>> findByUserId(Integer userId) {
        log.info("🔍 Fetching merchant by User ID: {}", userId);

        return merchantQueryRepository.findMerchantByUserId(userId)
                .map(merchant -> ApiResponse.<MerchantResponse>builder()
                        .status("success")
                        .message("Merchant retrieved successfully")
                        .data(MerchantResponse.from(merchant))
                        .build())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Merchant not found with User ID: {}", userId);
                    return Mono.just(ApiResponse.<MerchantResponse>builder()
                            .status("error")
                            .message("Merchant not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch merchant by User ID: {}", userId, e);
                    return Mono.just(ApiResponse.<MerchantResponse>builder()
                            .status("error")
                            .message("Failed to fetch merchant")
                            .data(null)
                            .build());
                });
    }
}