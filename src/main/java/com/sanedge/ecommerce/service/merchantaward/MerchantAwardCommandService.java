package com.sanedge.ecommerce.service.merchantaward;

import com.sanedge.ecommerce.domain.requests.merchantawrd.CreateMerchantAwardRequest;
import com.sanedge.ecommerce.domain.requests.merchantawrd.UpdateMerchantAwardRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponse;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface MerchantAwardCommandService {
    Mono<ApiResponse<MerchantAwardResponse>> createMerchantAward(CreateMerchantAwardRequest req);

    Mono<ApiResponse<MerchantAwardResponse>> updateMerchantAward(UpdateMerchantAwardRequest req);

    Mono<ApiResponse<MerchantAwardResponseDeleteAt>> trashedMerchantAward(Integer merchantAwardId);

    Mono<ApiResponse<MerchantAwardResponseDeleteAt>> restoreMerchantAward(Integer merchantAwardId);

    Mono<ApiResponse<Boolean>> deleteMerchantAwardPermanent(Integer merchantAwardId);

    Mono<ApiResponse<Boolean>> restoreAllMerchantAward();

    Mono<ApiResponse<Boolean>> deleteAllMerchantAwardPermanent();
}