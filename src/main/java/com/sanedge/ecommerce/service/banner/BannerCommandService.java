package com.sanedge.ecommerce.service.banner;

import com.sanedge.ecommerce.domain.requests.banner.CreateBannerRequest;
import com.sanedge.ecommerce.domain.requests.banner.UpdateBannerRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponse;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponseDeleteAt;

import reactor.core.publisher.Mono;

public interface BannerCommandService {
    Mono<ApiResponse<BannerResponse>> createBanner(CreateBannerRequest req);

    Mono<ApiResponse<BannerResponse>> updateBanner(UpdateBannerRequest req);

    Mono<ApiResponse<BannerResponseDeleteAt>> trashedBanner(Integer bannerId);

    Mono<ApiResponse<BannerResponseDeleteAt>> restoreBanner(Integer bannerId);

    Mono<ApiResponse<Boolean>> deleteBannerPermanent(Integer bannerId);

    Mono<ApiResponse<Boolean>> restoreAllBanner();

    Mono<ApiResponse<Boolean>> deleteAllBannerPermanent();
}