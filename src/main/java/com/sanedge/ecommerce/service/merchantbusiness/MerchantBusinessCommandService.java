package com.sanedge.ecommerce.service.merchantbusiness;

import com.sanedge.ecommerce.domain.requests.merchantbusiness.CreateMerchantBusinessRequest;
import com.sanedge.ecommerce.domain.requests.merchantbusiness.UpdateMerchantBusinessRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponse;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface MerchantBusinessCommandService {
    Mono<ApiResponse<MerchantBusinessResponse>> createMerchantBusiness(CreateMerchantBusinessRequest req);

    Mono<ApiResponse<MerchantBusinessResponse>> updateMerchantBusiness(UpdateMerchantBusinessRequest req);

    Mono<ApiResponse<MerchantBusinessResponseDeleteAt>> trashedMerchantBusiness(Integer merchantBusinessInfoId);

    Mono<ApiResponse<MerchantBusinessResponseDeleteAt>> restoreMerchantBusiness(Integer merchantBusinessInfoId);

    Mono<ApiResponse<Boolean>> deleteMerchantBusinessPermanent(Integer merchantBusinessInfoId);

    Mono<ApiResponse<Boolean>> restoreAllMerchantBusiness();

    Mono<ApiResponse<Boolean>> deleteAllMerchantBusinessPermanent();
}