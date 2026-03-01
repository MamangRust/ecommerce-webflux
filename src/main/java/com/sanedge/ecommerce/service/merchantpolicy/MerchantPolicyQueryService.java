package com.sanedge.ecommerce.service.merchantpolicy;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponse;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface MerchantPolicyQueryService {
    Mono<ApiResponsePagination<List<MerchantPoliciesResponse>>> findAll(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantPoliciesResponseDeleteAt>>> findByActive(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantPoliciesResponseDeleteAt>>> findByTrashed(FindAllMerchantRequest req);

    Mono<ApiResponse<MerchantPoliciesResponse>> findById(Integer id);
}