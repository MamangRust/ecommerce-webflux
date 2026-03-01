package com.sanedge.ecommerce.service.merchantpolicy;

import com.sanedge.ecommerce.domain.requests.merchantpolicy.CreateMerchantPolicyRequest;
import com.sanedge.ecommerce.domain.requests.merchantpolicy.UpdateMerchantPolicyRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponse;
import com.sanedge.ecommerce.domain.responses.merchantpolicy.MerchantPoliciesResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface MerchantPolicyCommandService {
    Mono<ApiResponse<MerchantPoliciesResponse>> create(CreateMerchantPolicyRequest request);

    Mono<ApiResponse<MerchantPoliciesResponse>> update(UpdateMerchantPolicyRequest request);

    Mono<ApiResponse<MerchantPoliciesResponseDeleteAt>> trash(Integer id);

    Mono<ApiResponse<MerchantPoliciesResponseDeleteAt>> restore(Integer id);

    Mono<ApiResponse<Boolean>> delete(Integer id);

    Mono<ApiResponse<Boolean>> restoreAll();

    Mono<ApiResponse<Boolean>> deleteAll();
}
