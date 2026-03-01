package com.sanedge.ecommerce.service.impl.slider;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.slider.FindAllSliderRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.slider.SliderResponse;
import com.sanedge.ecommerce.domain.responses.slider.SliderResponseDeleteAt;
import com.sanedge.ecommerce.repository.slider.SliderQueryRepository;
import com.sanedge.ecommerce.service.slider.SliderQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class SliderQueryImplService implements SliderQueryService {

    private final SliderQueryRepository sliderQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<SliderResponse>>> findAll(FindAllSliderRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching sliders | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<SliderResponse>> slidersMono = sliderQueryRepository
                .findSliders(keyword, pageSize, offset)
                .map(SliderResponse::from)
                .collectList();

        Mono<Long> countMono = sliderQueryRepository.countSliders(keyword);

        return Mono.zip(slidersMono, countMono)
                .map(tuple -> {
                    List<SliderResponse> sliders = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("✅ Found {} sliders", sliders.size());

                    return ApiResponsePagination.<List<SliderResponse>>builder()
                            .status("success")
                            .message("Sliders retrieved successfully")
                            .data(sliders)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve sliders", e);
                    return Mono.just(ApiResponsePagination.<List<SliderResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve sliders")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<SliderResponseDeleteAt>>> findByActive(FindAllSliderRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching active sliders | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<SliderResponseDeleteAt>> slidersMono = sliderQueryRepository
                .findActiveSliders(keyword, pageSize, offset)
                .map(SliderResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = sliderQueryRepository.countActiveSliders(keyword);

        return Mono.zip(slidersMono, countMono)
                .map(tuple -> {
                    List<SliderResponseDeleteAt> sliders = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("✅ Found {} active sliders", sliders.size());

                    return ApiResponsePagination.<List<SliderResponseDeleteAt>>builder()
                            .status("success")
                            .message("Active sliders retrieved successfully")
                            .data(sliders)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve active sliders", e);
                    return Mono.just(ApiResponsePagination.<List<SliderResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to retrieve active sliders")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<SliderResponseDeleteAt>>> findByTrashed(FindAllSliderRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Searching trashed sliders | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<SliderResponseDeleteAt>> slidersMono = sliderQueryRepository
                .findTrashedSliders(keyword, pageSize, offset)
                .map(SliderResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = sliderQueryRepository.countTrashedSliders(keyword);

        return Mono.zip(slidersMono, countMono)
                .map(tuple -> {
                    List<SliderResponseDeleteAt> sliders = tuple.getT1();
                    long total = tuple.getT2();

                    log.info("🗑️ Found {} trashed sliders", sliders.size());

                    return ApiResponsePagination.<List<SliderResponseDeleteAt>>builder()
                            .status("success")
                            .message("Trashed sliders retrieved successfully")
                            .data(sliders)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to retrieve trashed sliders", e);
                    return Mono.just(ApiResponsePagination.<List<SliderResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to retrieve trashed sliders")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }
}