package com.sanedge.ecommerce.service.merchant;

import com.sanedge.ecommerce.domain.requests.merchant.CreateMerchantRequest;
import com.sanedge.ecommerce.domain.requests.merchant.UpdateMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponse;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponseDeleteAt;

import reactor.core.publisher.Mono;

public interface MerchantCommandService {
    Mono<ApiResponse<MerchantResponse>> createMerchant(CreateMerchantRequest req);

    Mono<ApiResponse<MerchantResponse>> updateMerchant(UpdateMerchantRequest req);

    Mono<ApiResponse<MerchantResponseDeleteAt>> trashedMerchant(Integer merchantId);

    Mono<ApiResponse<MerchantResponseDeleteAt>> restoreMerchant(Integer merchantId);

    Mono<ApiResponse<Boolean>> deleteMerchantPermanent(Integer merchantId);

    Mono<ApiResponse<Boolean>> restoreAllMerchant();

    Mono<ApiResponse<Boolean>> deleteAllMerchantPermanent();
}