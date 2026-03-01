package com.sanedge.ecommerce.service.impl.merchantbusiness;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponse;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponseDeleteAt;
import com.sanedge.ecommerce.repository.merchantbusiness.MerchantBusinessQueryRepository;
import com.sanedge.ecommerce.service.merchantbusiness.MerchantBusinessQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantBusinessQueryImplService implements MerchantBusinessQueryService {

        private final MerchantBusinessQueryRepository merchantBusinessQueryRepository;

        @Override
        public Mono<ApiResponsePagination<List<MerchantBusinessResponse>>> findAll(FindAllMerchantRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Finding all merchant business info with search: {}", keyword == null ? "None" : keyword);

                Mono<List<MerchantBusinessResponse>> businessMono = merchantBusinessQueryRepository
                                .findMerchantBusinessInformation(keyword, pageSize, offset)
                                .map(MerchantBusinessResponse::from)
                                .collectList();

                Mono<Long> countMono = merchantBusinessQueryRepository.countMerchantBusinessInformation(keyword);

                return Mono.zip(businessMono, countMono)
                                .map(tuple -> {
                                        List<MerchantBusinessResponse> business = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} merchant business information", business.size());

                                        return ApiResponsePagination.<List<MerchantBusinessResponse>>builder()
                                                        .status("success")
                                                        .message("Merchant business information retrieved successfully")
                                                        .data(business)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch merchant business information", e);
                                        return Mono.just(ApiResponsePagination.<List<MerchantBusinessResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch merchant business information")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<MerchantBusinessResponseDeleteAt>>> findByActive(
                        FindAllMerchantRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Finding all ACTIVE merchant business info");

                Mono<List<MerchantBusinessResponseDeleteAt>> businessMono = merchantBusinessQueryRepository
                                .findActiveMerchantBusinessInformation(keyword, pageSize, offset)
                                .map(MerchantBusinessResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = merchantBusinessQueryRepository.countActiveMerchantBusinessInformation(keyword);

                return Mono.zip(businessMono, countMono)
                                .map(tuple -> {
                                        List<MerchantBusinessResponseDeleteAt> business = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} active merchant business information", business.size());

                                        return ApiResponsePagination.<List<MerchantBusinessResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Active merchant business information retrieved successfully")
                                                        .data(business)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch ACTIVE merchant business information", e);
                                        return Mono.just(ApiResponsePagination
                                                        .<List<MerchantBusinessResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch active merchant business information")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<MerchantBusinessResponseDeleteAt>>> findByTrashed(
                        FindAllMerchantRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🗑️ Finding all TRASHED merchant business info");

                Mono<List<MerchantBusinessResponseDeleteAt>> businessMono = merchantBusinessQueryRepository
                                .findTrashedMerchantBusinessInformation(keyword, pageSize, offset)
                                .map(MerchantBusinessResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = merchantBusinessQueryRepository.countTrashedMerchantBusinessInformation(keyword);

                return Mono.zip(businessMono, countMono)
                                .map(tuple -> {
                                        List<MerchantBusinessResponseDeleteAt> business = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("🗑️ Found {} trashed merchant business information", business.size());

                                        return ApiResponsePagination.<List<MerchantBusinessResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Trashed merchant business information retrieved successfully")
                                                        .data(business)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch TRASHED merchant business information", e);
                                        return Mono.just(ApiResponsePagination
                                                        .<List<MerchantBusinessResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch trashed merchant business information")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponse<MerchantBusinessResponse>> findById(Integer merchantId) {
                log.info("🔍 Finding merchant business info by ID: {}", merchantId);

                return merchantBusinessQueryRepository.findById(merchantId)
                                .map(business -> ApiResponse.<MerchantBusinessResponse>builder()
                                                .status("success")
                                                .message("Merchant business info retrieved successfully")
                                                .data(MerchantBusinessResponse.from(business))
                                                .build())
                                .switchIfEmpty(Mono.defer(() -> {
                                        log.warn("⚠️ Merchant business info not found with id: {}", merchantId);
                                        return Mono.just(ApiResponse.<MerchantBusinessResponse>builder()
                                                        .status("error")
                                                        .message("Merchant business info not found with id "
                                                                        + merchantId)
                                                        .data(null)
                                                        .build());
                                }))
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to retrieve merchant business info: {}", e.getMessage(), e);
                                        return Mono.just(ApiResponse.<MerchantBusinessResponse>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve merchant business info")
                                                        .data(null)
                                                        .build());
                                });
        }
}