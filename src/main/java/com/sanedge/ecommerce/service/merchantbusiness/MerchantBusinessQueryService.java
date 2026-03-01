package com.sanedge.ecommerce.service.merchantbusiness;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponse;
import com.sanedge.ecommerce.domain.responses.merchantbusiness.MerchantBusinessResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface MerchantBusinessQueryService {
    Mono<ApiResponsePagination<List<MerchantBusinessResponse>>> findAll(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantBusinessResponseDeleteAt>>> findByActive(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantBusinessResponseDeleteAt>>> findByTrashed(FindAllMerchantRequest req);

    Mono<ApiResponse<MerchantBusinessResponse>> findById(Integer merchantId);
}