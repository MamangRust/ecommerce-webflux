package com.sanedge.ecommerce.service.merchantdetail;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailRelationResponse;
import com.sanedge.ecommerce.domain.responses.merchantdetail.MerchantDetailRelationResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface MerchantDetailQueryService {
    Mono<ApiResponsePagination<List<MerchantDetailRelationResponse>>> findAll(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantDetailRelationResponseDeleteAt>>> findByActive(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantDetailRelationResponseDeleteAt>>> findByTrashed(FindAllMerchantRequest req);

    Mono<ApiResponse<MerchantDetailRelationResponse>> findById(Integer merchantID);
}