package com.sanedge.ecommerce.service.impl.merchantaward;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponse;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponseDeleteAt;
import com.sanedge.ecommerce.repository.merchantaward.MerchantAwardQueryRepository;
import com.sanedge.ecommerce.service.merchantaward.MerchantAwardQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantAwardQueryImplService implements MerchantAwardQueryService {

        private final MerchantAwardQueryRepository merchantAwardQueryRepository;

        @Override
        public Mono<ApiResponsePagination<List<MerchantAwardResponse>>> findAll(FindAllMerchantRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Searching merchant awards | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<MerchantAwardResponse>> awardsMono = merchantAwardQueryRepository
                                .findMerchantAwards(keyword, pageSize, offset)
                                .map(MerchantAwardResponse::from)
                                .collectList();

                Mono<Long> countMono = merchantAwardQueryRepository.countMerchantAwards(keyword);

                return Mono.zip(awardsMono, countMono)
                                .map(tuple -> {
                                        List<MerchantAwardResponse> awards = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} merchant awards", awards.size());

                                        return ApiResponsePagination.<List<MerchantAwardResponse>>builder()
                                                        .status("success")
                                                        .message("Merchant awards retrieved successfully")
                                                        .data(awards)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch merchant awards", e);
                                        return Mono.just(ApiResponsePagination.<List<MerchantAwardResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch merchant awards")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<MerchantAwardResponseDeleteAt>>> findByActive(
                        FindAllMerchantRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Searching ACTIVE merchant awards");

                Mono<List<MerchantAwardResponseDeleteAt>> awardsMono = merchantAwardQueryRepository
                                .findActiveMerchantAwards(keyword, pageSize, offset)
                                .map(MerchantAwardResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = merchantAwardQueryRepository.countActiveMerchantAwards(keyword);

                return Mono.zip(awardsMono, countMono)
                                .map(tuple -> {
                                        List<MerchantAwardResponseDeleteAt> awards = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} active merchant awards", awards.size());

                                        return ApiResponsePagination.<List<MerchantAwardResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Active merchant awards retrieved successfully")
                                                        .data(awards)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch active merchant awards", e);
                                        return Mono.just(ApiResponsePagination
                                                        .<List<MerchantAwardResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch active merchant awards")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<MerchantAwardResponseDeleteAt>>> findByTrashed(
                        FindAllMerchantRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🗑️ Searching TRASHED merchant awards");

                Mono<List<MerchantAwardResponseDeleteAt>> awardsMono = merchantAwardQueryRepository
                                .findTrashedMerchantAwards(keyword, pageSize, offset)
                                .map(MerchantAwardResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = merchantAwardQueryRepository.countTrashedMerchantAwards(keyword);

                return Mono.zip(awardsMono, countMono)
                                .map(tuple -> {
                                        List<MerchantAwardResponseDeleteAt> awards = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("🗑️ Found {} trashed merchant awards", awards.size());

                                        return ApiResponsePagination.<List<MerchantAwardResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Trashed merchant awards retrieved successfully")
                                                        .data(awards)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch trashed merchant awards", e);
                                        return Mono.just(ApiResponsePagination
                                                        .<List<MerchantAwardResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch trashed merchant awards")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponse<MerchantAwardResponse>> findById(Integer merchantAwardId) {
                log.info("🔍 Finding merchant award by ID: {}", merchantAwardId);

                return merchantAwardQueryRepository.findMerchantAwardById(merchantAwardId.longValue())
                                .map(award -> ApiResponse.<MerchantAwardResponse>builder()
                                                .status("success")
                                                .message("Merchant award retrieved successfully")
                                                .data(MerchantAwardResponse.from(award))
                                                .build())
                                .switchIfEmpty(Mono.defer(() -> {
                                        log.warn("⚠️ Merchant award not found with id: {}", merchantAwardId);
                                        return Mono.just(ApiResponse.<MerchantAwardResponse>builder()
                                                        .status("error")
                                                        .message("Merchant award not found with id " + merchantAwardId)
                                                        .data(null)
                                                        .build());
                                }))
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch merchant award by ID", e);
                                        return Mono.just(ApiResponse.<MerchantAwardResponse>builder()
                                                        .status("error")
                                                        .message("Failed to fetch merchant award")
                                                        .data(null)
                                                        .build());
                                });
        }
}