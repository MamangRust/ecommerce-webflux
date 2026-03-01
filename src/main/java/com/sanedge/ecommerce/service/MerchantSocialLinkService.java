package com.sanedge.ecommerce.service;

import com.sanedge.ecommerce.domain.requests.merchantsociallink.CreateMerchantSocialRequest;
import com.sanedge.ecommerce.domain.requests.merchantsociallink.UpdateMerchantSocialRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.merchantsociallink.MerchantSocialMediaLinkResponse;
import com.sanedge.ecommerce.domain.responses.merchantsociallink.MerchantSocialMediaLinkResponseDeleteAt;

import reactor.core.publisher.Mono;

public interface MerchantSocialLinkService {
    Mono<ApiResponse<MerchantSocialMediaLinkResponse>> create(CreateMerchantSocialRequest merchantSocialRequest);

    Mono<ApiResponse<MerchantSocialMediaLinkResponse>> update(UpdateMerchantSocialRequest merchantSocialRequest);

    Mono<ApiResponse<MerchantSocialMediaLinkResponseDeleteAt>> trash(Integer id);

    Mono<ApiResponse<MerchantSocialMediaLinkResponseDeleteAt>> restore(Integer id);

    Mono<ApiResponse<Boolean>> delete(Integer id);

    Mono<ApiResponse<Boolean>> restoreAll();

    Mono<ApiResponse<Boolean>> deleteAll();
}