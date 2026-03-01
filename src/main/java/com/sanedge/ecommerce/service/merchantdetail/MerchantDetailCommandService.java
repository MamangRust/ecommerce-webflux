package com.sanedge.ecommerce.service.merchantdetail;

import com.sanedge.ecommerce.domain.requests.merchantdetail.CreateMerchantDetailRequest;
import com.sanedge.ecommerce.domain.requests.merchantdetail.UpdateMerchantDetailRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailResponse;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface MerchantDetailCommandService {
    Mono<ApiResponse<MerchantDetailResponse>> createMerchant(CreateMerchantDetailRequest req);

    Mono<ApiResponse<MerchantDetailResponse>> updateMerchant(UpdateMerchantDetailRequest req);

    Mono<ApiResponse<MerchantDetailResponseDeleteAt>> trashedMerchant(Integer merchantID);

    Mono<ApiResponse<MerchantDetailResponseDeleteAt>> restoreMerchant(Integer merchantID);

    Mono<ApiResponse<Boolean>> deleteMerchantPermanent(Integer merchantID);

    Mono<ApiResponse<Boolean>> restoreAllMerchant();

    Mono<ApiResponse<Boolean>> deleteAllMerchantPermanent();
}