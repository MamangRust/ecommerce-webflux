package com.sanedge.ecommerce.service.merchant;

import java.util.List;

import com.sanedge.ecommerce.domain.requests.merchant.FindAllMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponse;
import com.sanedge.ecommerce.domain.responses.merchant.MerchantResponseDeleteAt;

import reactor.core.publisher.Mono;

public interface MerchantQueryService {
    Mono<ApiResponsePagination<List<MerchantResponse>>> findAll(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByActive(FindAllMerchantRequest req);

    Mono<ApiResponsePagination<List<MerchantResponseDeleteAt>>> findByTrashed(FindAllMerchantRequest req);

    Mono<ApiResponse<MerchantResponse>> findById(Integer merchantId);

    Mono<ApiResponse<MerchantResponse>> findByUserId(Integer userId);
}