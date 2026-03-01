package com.sanedge.ecommerce.service.impl.merchantpolicy;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponse;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponseDeleteAt;
import com.sanedge.ecommerce.repository.merchantpolicy.MerchantPolicyQueryRepository;
import com.sanedge.ecommerce.service.merchantpolicy.MerchantPolicyQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class MerchantPolicyQueryImplService implements MerchantPolicyQueryService {

    private final MerchantPolicyQueryRepository merchantPolicyQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<MerchantPoliciesResponse>>> findAll(FindAllMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching all merchant policies | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<MerchantPoliciesResponse>> policiesMono = merchantPolicyQueryRepository
                .findMerchantPolicies(keyword, pageSize, offset)
                .map(MerchantPoliciesResponse::from)
                .collectList();

        Mono<Long> countMono = merchantPolicyQueryRepository.countMerchantPolicies(keyword);

        return Mono.zip(policiesMono, countMono)
                .map(tuple -> {
                    List<MerchantPoliciesResponse> policies = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} merchant policies", policies.size());

                    return ApiResponsePagination.<List<MerchantPoliciesResponse>>builder()
                            .status("success")
                            .message("Merchant policies retrieved successfully")
                            .data(policies)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Error while fetching merchant policies", e);
                    return Mono.just(ApiResponsePagination.<List<MerchantPoliciesResponse>>builder()
                            .status("error")
                            .message("Failed to fetch merchant policies")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<MerchantPoliciesResponseDeleteAt>>> findByActive(FindAllMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching active merchant policies | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<MerchantPoliciesResponseDeleteAt>> policiesMono = merchantPolicyQueryRepository
                .findActiveMerchantPolicies(keyword, pageSize, offset)
                .map(MerchantPoliciesResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = merchantPolicyQueryRepository.countActiveMerchantPolicies(keyword);

        return Mono.zip(policiesMono, countMono)
                .map(tuple -> {
                    List<MerchantPoliciesResponseDeleteAt> policies = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} active merchant policies", policies.size());

                    return ApiResponsePagination.<List<MerchantPoliciesResponseDeleteAt>>builder()
                            .status("success")
                            .message("Active merchant policies retrieved successfully")
                            .data(policies)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Error while fetching active merchant policies", e);
                    return Mono.just(ApiResponsePagination.<List<MerchantPoliciesResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch active merchant policies")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<MerchantPoliciesResponseDeleteAt>>> findByTrashed(FindAllMerchantRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Searching trashed merchant policies | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<MerchantPoliciesResponseDeleteAt>> policiesMono = merchantPolicyQueryRepository
                .findTrashedMerchantPolicies(keyword, pageSize, offset)
                .map(MerchantPoliciesResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = merchantPolicyQueryRepository.countTrashedMerchantPolicies(keyword);

        return Mono.zip(policiesMono, countMono)
                .map(tuple -> {
                    List<MerchantPoliciesResponseDeleteAt> policies = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("🗑️ Found {} trashed merchant policies", policies.size());

                    return ApiResponsePagination.<List<MerchantPoliciesResponseDeleteAt>>builder()
                            .status("success")
                            .message("Trashed merchant policies retrieved successfully")
                            .data(policies)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Error while fetching trashed merchant policies", e);
                    return Mono.just(ApiResponsePagination.<List<MerchantPoliciesResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch trashed merchant policies")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<MerchantPoliciesResponse>> findById(Integer id) {
        log.info("🔍 Finding merchant policy by id={}", id);

        return merchantPolicyQueryRepository.findById(id.longValue())
                .map(policy -> ApiResponse.<MerchantPoliciesResponse>builder()
                        .status("success")
                        .message("Merchant policy retrieved successfully")
                        .data(MerchantPoliciesResponse.from(policy))
                        .build())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Merchant policy not found with id={}", id);
                    return Mono.just(ApiResponse.<MerchantPoliciesResponse>builder()
                            .status("error")
                            .message("Merchant policy not found with id=" + id)
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Error while fetching merchant policy by id={}", id, e);
                    return Mono.just(ApiResponse.<MerchantPoliciesResponse>builder()
                            .status("error")
                            .message("Failed to fetch merchant policy")
                            .data(null)
                            .build());
                });
    }
}