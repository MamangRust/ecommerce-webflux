package com.sanedge.ecommerce.service.merchantaward;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponse;
import com.sanedge.ecommerce.domain.responses.merchantaward.MerchantAwardResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface MerchantAwardQueryService {
    Mono<ApiResponsePagination<List<MerchantAwardResponse>>> findAll(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantAwardResponseDeleteAt>>> findByActive(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantAwardResponseDeleteAt>>> findByTrashed(FindAllMerchantRequest req);

    Mono<ApiResponse<MerchantAwardResponse>> findById(Integer merchantAwardId);
}