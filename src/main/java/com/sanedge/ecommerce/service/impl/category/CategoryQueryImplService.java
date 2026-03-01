package com.sanedge.ecommerce.service.impl.category;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.category.FindAllCategoryRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoryResponseDeleteAt;
import com.sanedge.ecommerce.repository.category.CategoryQueryRepository;
import com.sanedge.ecommerce.service.category.CategoryQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class CategoryQueryImplService implements CategoryQueryService {

    private final CategoryQueryRepository categoryQueryRepository;

    @Override
    public Mono<ApiResponsePagination<List<CategoryResponse>>> findAll(FindAllCategoryRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching all categories | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<CategoryResponse>> categoriesMono = categoryQueryRepository
                .findAllCategories(keyword, pageSize, offset)
                .map(CategoryResponse::from)
                .collectList();

        Mono<Long> countMono = categoryQueryRepository.countAllCategories(keyword);

        return Mono.zip(categoriesMono, countMono)
                .map(tuple -> {
                    List<CategoryResponse> categories = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} categories", categories.size());

                    return ApiResponsePagination.<List<CategoryResponse>>builder()
                            .status("success")
                            .message("Categories retrieved successfully")
                            .data(categories)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch categories", e);
                    return Mono.just(ApiResponsePagination.<List<CategoryResponse>>builder()
                            .status("error")
                            .message("Failed to fetch categories")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<CategoryResponseDeleteAt>>> findByActive(FindAllCategoryRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🔍 Searching active categories | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<CategoryResponseDeleteAt>> categoriesMono = categoryQueryRepository
                .findActiveCategories(keyword, pageSize, offset)
                .map(CategoryResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = categoryQueryRepository.countActiveCategories(keyword);

        return Mono.zip(categoriesMono, countMono)
                .map(tuple -> {
                    List<CategoryResponseDeleteAt> categories = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("✅ Found {} active categories", categories.size());

                    return ApiResponsePagination.<List<CategoryResponseDeleteAt>>builder()
                            .status("success")
                            .message("Active categories retrieved successfully")
                            .data(categories)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch active categories", e);
                    return Mono.just(ApiResponsePagination.<List<CategoryResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch active categories")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponsePagination<List<CategoryResponseDeleteAt>>> findByTrashed(FindAllCategoryRequest req) {
        int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
        int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
        int offset = page * pageSize;
        String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

        log.info("🗑️ Searching trashed categories | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                keyword == null ? "None" : keyword);

        Mono<List<CategoryResponseDeleteAt>> categoriesMono = categoryQueryRepository
                .findTrashedCategories(keyword, pageSize, offset)
                .map(CategoryResponseDeleteAt::from)
                .collectList();

        Mono<Long> countMono = categoryQueryRepository.countTrashedCategories(keyword);

        return Mono.zip(categoriesMono, countMono)
                .map(tuple -> {
                    List<CategoryResponseDeleteAt> categories = tuple.getT1();
                    long total = tuple.getT2();
                    log.info("🗑️ Found {} trashed categories", categories.size());

                    return ApiResponsePagination.<List<CategoryResponseDeleteAt>>builder()
                            .status("success")
                            .message("Trashed categories retrieved successfully")
                            .data(categories)
                            .pagination(PaginationMeta.fromSpringPage(page, pageSize, total))
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch trashed categories", e);
                    return Mono.just(ApiResponsePagination.<List<CategoryResponseDeleteAt>>builder()
                            .status("error")
                            .message("Failed to fetch trashed categories")
                            .data(null)
                            .pagination(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<CategoryResponse>> findById(Integer categoryId) {
        log.info("🔎 Finding category by ID: {}", categoryId);

        return categoryQueryRepository.findCategoryById(categoryId.longValue())
                .map(category -> ApiResponse.<CategoryResponse>builder()
                        .status("success")
                        .message("Category retrieved successfully")
                        .data(CategoryResponse.from(category))
                        .build())
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("⚠️ Category not found with ID: {}", categoryId);
                    return Mono.just(ApiResponse.<CategoryResponse>builder()
                            .status("error")
                            .message("Category not found")
                            .data(null)
                            .build());
                }))
                .onErrorResume(e -> {
                    log.error("❌ Failed to fetch category by id={}", categoryId, e);
                    return Mono.just(ApiResponse.<CategoryResponse>builder()
                            .status("error")
                            .message("Failed to fetch category")
                            .data(null)
                            .build());
                });
    }
}