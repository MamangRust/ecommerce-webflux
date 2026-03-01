package com.sanedge.ecommerce.service.impl.banner;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.banner.FindAllBannerRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponse;
import com.sanedge.ecommerce.domain.responses.banner.BannerResponseDeleteAt;
import com.sanedge.ecommerce.repository.banner.BannerQueryRepository;
import com.sanedge.ecommerce.service.banner.BannerQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class BannerQueryImplService implements BannerQueryService {

    private final BannerQueryRepository bannerQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<BannerResponse>>> findAll(FindAllBannerRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching all banners | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<BannerResponse>> bannersMono = bannerQueryRepository
                .findBanners(keyword, pageSize, offset)
                .map(BannerResponse::from)
                .collectList();

        Mono<Long> countMono = bannerQueryRepository.countBanners(keyword);

        return Mono.zip(bannersMono, countMono)
                .map(tuple -> {
                    List<BannerResponse> banners = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} banners", banners.size());

                    return ApiResponsePagination.<List<BannerResponse>>builder()
                            .status("success")
                            .message("Banners retrieved successfully")
                            .data(banners)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch banners", e);
                    return Mono.just(ApiResponsePagination.<List<BannerResponse>>builder()
                            .status("error")
                            .message("Failed to fetch banners")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<BannerResponseDeleteAt>>> findByActive(FindAllBannerRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching active banners | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<BannerResponseDeleteAt>> bannersMono = bannerQueryRepository
                .findActiveBanners(keyword, pageSize, offset)
                .map(BannerResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = bannerQueryRepository.countActiveBanners(keyword);

        return Mono.zip(bannersMono, countMono)
                .map(tuple -> {
                    List<BannerResponseDeleteAt> banners = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} active banners", banners.size());

                    return ApiResponsePagination.<List<BannerResponseDeleteAt>>builder()
                            .status("success")
                            .message("Active banners retrieved successfully")
                            .data(banners)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch active banners", e);
                    return Mono.just(ApiResponsePagination.<List<BannerResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch active banners")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<BannerResponseDeleteAt>>> findByTrashed(FindAllBannerRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Searching trashed banners | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<BannerResponseDeleteAt>> bannersMono = bannerQueryRepository
                .findTrashedBanners(keyword, pageSize, offset)
                .map(BannerResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = bannerQueryRepository.countTrashedBanners(keyword);

        return Mono.zip(bannersMono, countMono)
                .map(tuple -> {
                    List<BannerResponseDeleteAt> banners = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("🗑️ Found {} trashed banners", banners.size());

                    return ApiResponsePagination.<List<BannerResponseDeleteAt>>builder()
                            .status("success")
                            .message("Trashed banners retrieved successfully")
                            .data(banners)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch trashed banners", e);
                    return Mono.just(ApiResponsePagination.<List<BannerResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch trashed banners")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<BannerResponse>> findById(Integer id) {
        log.info("🔍 Finding banner by id={}", id);

        return bannerQueryRepository.findById(id.longValue())
                .map(banner -> ApiResponse.<BannerResponse>builder()
                        .status("success")
                        .message("Banner retrieved successfully")
                        .data(BannerResponse.from(banner))
                        .build())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Banner not found with id={}", id);
                    return Mono.just(ApiResponse.<BannerResponse>builder()
                            .status("error")
                            .message("Banner not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch banner by id={}", id, e);
                    return Mono.just(ApiResponse.<BannerResponse>builder()
                            .status("error")
                            .message("Failed to fetch banner")
                            .data(null)
                            .build());
                });
    }
}