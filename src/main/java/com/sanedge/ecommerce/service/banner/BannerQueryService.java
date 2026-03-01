package com.sanedge.ecommerce.service.banner;

import java.util.List;

import com.sanedge.ecommerce.domain.requests.banner.FindAllBannerRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponse;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponseDeleteAt;

import reactor.core.publisher.Mono;

public interface BannerQueryService {
    Mono<ApiResponsePagination<List<BannerResponse>>> findAll(FindAllBannerRequest req);

    Mono<ApiResponsePagination<List<BannerResponseDeleteAt>>> findByActive(FindAllBannerRequest req);

    Mono<ApiResponsePagination<List<BannerResponseDeleteAt>>> findByTrashed(FindAllBannerRequest req);

    Mono<ApiResponse<BannerResponse>> findById(Integer bannerId);
}