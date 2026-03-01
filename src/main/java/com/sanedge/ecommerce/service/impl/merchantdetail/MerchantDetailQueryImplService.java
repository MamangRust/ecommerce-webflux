package com.sanedge.ecommerce.service.impl.merchantdetail;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailRelationResponse;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailRelationResponseDeleteAt;
import com.sanedge.ecommerce.repository.merchantdetail.MerchantDetailQueryRepository;
import com.sanedge.ecommerce.service.merchantdetail.MerchantDetailQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantDetailQueryImplService implements MerchantDetailQueryService {

    private final MerchantDetailQueryRepository merchantDetailQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<MerchantDetailRelationResponse>>> findAll(FindAllMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching all merchant details | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<MerchantDetailRelationResponse>> detailsMono = merchantDetailQueryRepository
                .findAllWithSocialLinks(keyword, pageSize, offset)
                .map(MerchantDetailRelationResponse::from)
                .collectList();

        Mono<Long> countMono = merchantDetailQueryRepository.countAllWithSocialLinks(keyword);

        return Mono.zip(detailsMono, countMono)
                .map(tuple -> {
                    List<MerchantDetailRelationResponse> details = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} merchant details", details.size());

                    return ApiResponsePagination.<List<MerchantDetailRelationResponse>>builder()
                            .status("success")
                            .message("Merchant details retrieved successfully")
                            .data(details)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve merchant details", e);
                    return Mono.just(ApiResponsePagination.<List<MerchantDetailRelationResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve merchant details")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<MerchantDetailRelationResponseDeleteAt>>> findByActive(FindAllMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching active merchant details | Page: {}, Size: {}", page + 1, pageSize);

        Mono<List<MerchantDetailRelationResponseDeleteAt>> detailsMono = merchantDetailQueryRepository
                .findActiveWithSocialLinks(keyword, pageSize, offset)
                .map(MerchantDetailRelationResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = merchantDetailQueryRepository.countActiveWithSocialLinks(keyword);

        return Mono.zip(detailsMono, countMono)
                .map(tuple -> {
                    List<MerchantDetailRelationResponseDeleteAt> details = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} active merchant details", details.size());

                    return ApiResponsePagination.<List<MerchantDetailRelationResponseDeleteAt>>builder()
                            .status("success")
                            .message("Active merchant details retrieved successfully")
                            .data(details)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve active merchant details", e);
                    return Mono.just(ApiResponsePagination.<List<MerchantDetailRelationResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to retrieve active merchant details")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<MerchantDetailRelationResponseDeleteAt>>> findByTrashed(FindAllMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Searching trashed merchant details | Page: {}, Size: {}", page + 1, pageSize);

        Mono<List<MerchantDetailRelationResponseDeleteAt>> detailsMono = merchantDetailQueryRepository
                .findTrashedWithSocialLinks(keyword, pageSize, offset)
                .map(MerchantDetailRelationResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = merchantDetailQueryRepository.countTrashedWithSocialLinks(keyword);

        return Mono.zip(detailsMono, countMono)
                .map(tuple -> {
                    List<MerchantDetailRelationResponseDeleteAt> details = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("🗑️ Found {} trashed merchant details", details.size());

                    return ApiResponsePagination.<List<MerchantDetailRelationResponseDeleteAt>>builder()
                            .status("success")
                            .message("Trashed merchant details retrieved successfully")
                            .data(details)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve trashed merchant details", e);
                    return Mono.just(ApiResponsePagination.<List<MerchantDetailRelationResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to retrieve trashed merchant details")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantDetailRelationResponse>> findById(Integer merchantID) {
        log.info("🔍 Searching merchant detail by ID: {}", merchantID);

        return merchantDetailQueryRepository.findByIdWithSocialLinks(merchantID.longValue())
                .map(entity -> {
                    log.info("✅ Found merchant detail with ID: {}", merchantID);
                    return ApiResponse.<MerchantDetailRelationResponse>builder()
                            .status("success")
                            .message("Merchant Detail retrieved successfully")
                            .data(MerchantDetailRelationResponse.from(entity))
                            .build();
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Merchant detail not found with ID: {}", merchantID);
                    return Mono.just(ApiResponse.<MerchantDetailRelationResponse>builder()
                            .status("error")
                            .message("Merchant detail not found with ID: " + merchantID)
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve merchant detail by ID {}", merchantID, e);
                    return Mono.just(ApiResponse.<MerchantDetailRelationResponse>builder()
                            .status("error")
                            .message("Failed to retrieve merchant detail")
                            .data(null)
                            .build());
                });
    }
}