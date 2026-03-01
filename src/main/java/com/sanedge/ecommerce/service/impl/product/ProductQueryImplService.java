package com.sanedge.ecommerce.service.impl.product;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.product.FindAllProductByCategoryRequest;
import com.sanedge.ecommerce.domain.requests.product.FindAllProductByMerchantRequest;
import com.sanedge.ecommerce.domain.requests.product.FindAllProductRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.api.PaginationMeta;
import com.sanedge.ecommerce.domain.responses.product.ProductResponse;
import com.sanedge.ecommerce.domain.responses.product.ProductResponseDeleteAt;
import com.sanedge.ecommerce.repository.product.ProductQueryRepository;
import com.sanedge.ecommerce.service.product.ProductQueryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductQueryImplService implements ProductQueryService {
        private final ProductQueryRepository productQueryRepository;

        @Override
        public Mono<ApiResponsePagination<List<ProductResponse>>> findAll(FindAllProductRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Fetching products | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<ProductResponse>> productsMono = productQueryRepository
                                .findProducts(keyword, pageSize, offset)
                                .map(ProductResponse::from)
                                .collectList();

                Mono<Long> countMono = productQueryRepository.countProducts(keyword);

                return Mono.zip(productsMono, countMono)
                                .map(tuple -> {
                                        List<ProductResponse> products = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} products", products.size());

                                        return ApiResponsePagination.<List<ProductResponse>>builder()
                                                        .status("success")
                                                        .message("Products retrieved successfully")
                                                        .data(products)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch products", e);
                                        return Mono.just(ApiResponsePagination.<List<ProductResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch products")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<ProductResponseDeleteAt>>> findActiveProducts(
                        FindAllProductRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Fetching ACTIVE products | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<ProductResponseDeleteAt>> productsMono = productQueryRepository
                                .findActiveProducts(keyword, pageSize, offset)
                                .map(ProductResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = productQueryRepository.countActiveProducts(keyword);

                return Mono.zip(productsMono, countMono)
                                .map(tuple -> {
                                        List<ProductResponseDeleteAt> products = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} active products", products.size());

                                        return ApiResponsePagination.<List<ProductResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Active products retrieved successfully")
                                                        .data(products)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch active products", e);
                                        return Mono.just(ApiResponsePagination.<List<ProductResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch active products")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<ProductResponseDeleteAt>>> findTrashedProducts(
                        FindAllProductRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🗑️ Fetching TRASHED products | Page: {}, Size: {}, Search: {}", page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<ProductResponseDeleteAt>> productsMono = productQueryRepository
                                .findTrashedProducts(keyword, pageSize, offset)
                                .map(ProductResponseDeleteAt::from)
                                .collectList();

                Mono<Long> countMono = productQueryRepository.countTrashedProducts(keyword);

                return Mono.zip(productsMono, countMono)
                                .map(tuple -> {
                                        List<ProductResponseDeleteAt> products = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("🗑️ Found {} trashed products", products.size());

                                        return ApiResponsePagination.<List<ProductResponseDeleteAt>>builder()
                                                        .status("success")
                                                        .message("Trashed products retrieved successfully")
                                                        .data(products)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch trashed products", e);
                                        return Mono.just(ApiResponsePagination.<List<ProductResponseDeleteAt>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch trashed products")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<ProductResponse>>> findByMerchant(FindAllProductByMerchantRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                // Logika: Jika categoryId adalah 0, anggap null (semua kategori)
                Integer categoryId = (req.getCategoryId() != null && req.getCategoryId() > 0) ? req.getCategoryId()
                                : null;

                log.info("🔍 Fetching products by merchant | MerchantID: {}, CategoryID: {}, Page: {}, Size: {}, Search: {}",
                                req.getMerchantId(), categoryId, page + 1, pageSize,
                                keyword == null ? "None" : keyword);

                Mono<List<ProductResponse>> productsMono = productQueryRepository
                                .findProductsByMerchant(
                                                req.getMerchantId(),
                                                keyword,
                                                categoryId,
                                                req.getMinPrice(),
                                                req.getMaxPrice(),
                                                pageSize,
                                                offset)
                                .map(ProductResponse::from)
                                .collectList();

                Mono<Long> countMono = productQueryRepository.countProductsByMerchant(
                                req.getMerchantId(),
                                keyword,
                                categoryId,
                                req.getMinPrice(),
                                req.getMaxPrice());

                return Mono.zip(productsMono, countMono)
                                .map(tuple -> {
                                        List<ProductResponse> products = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} products for merchant {}", products.size(),
                                                        req.getMerchantId());

                                        return ApiResponsePagination.<List<ProductResponse>>builder()
                                                        .status("success")
                                                        .message("Products by merchant retrieved successfully")
                                                        .data(products)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch products for merchant {}", req.getMerchantId(), e);
                                        return Mono.just(ApiResponsePagination.<List<ProductResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch products by merchant")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponsePagination<List<ProductResponse>>> findByCategoryName(
                        FindAllProductByCategoryRequest req) {
                int page = req.getPage() > 0 ? req.getPage() - 1 : 0;
                int pageSize = req.getPageSize() > 0 ? req.getPageSize() : 10;
                int offset = page * pageSize;
                String keyword = (req.getSearch() != null && !req.getSearch().isEmpty()) ? req.getSearch() : null;

                log.info("🔍 Fetching products by category | Category: {}, Page: {}, Size: {}, Search: {}",
                                req.getCategoryName(), page + 1, pageSize, keyword == null ? "None" : keyword);

                Mono<List<ProductResponse>> productsMono = productQueryRepository
                                .findProductsByCategoryName(
                                                req.getCategoryName(),
                                                keyword,
                                                req.getMinPrice(),
                                                req.getMaxPrice(),
                                                pageSize,
                                                offset)
                                .map(ProductResponse::from)
                                .collectList();

                Mono<Long> countMono = productQueryRepository.countProductsByCategoryName(
                                req.getCategoryName(),
                                keyword,
                                req.getMinPrice(),
                                req.getMaxPrice());

                return Mono.zip(productsMono, countMono)
                                .map(tuple -> {
                                        List<ProductResponse> products = tuple.getT1();
                                        long total = tuple.getT2();
                                        log.info("✅ Found {} products for category {}", products.size(),
                                                        req.getCategoryName());

                                        return ApiResponsePagination.<List<ProductResponse>>builder()
                                                        .status("success")
                                                        .message("Products by category retrieved successfully")
                                                        .data(products)
                                                        .pagination(PaginationMeta.fromSpringPage(page, pageSize,
                                                                        total))
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch products for category {}", req.getCategoryName(),
                                                        e);
                                        return Mono.just(ApiResponsePagination.<List<ProductResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch products by category")
                                                        .data(null)
                                                        .pagination(null)
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponse<ProductResponse>> findById(Long productId) {
                log.info("🔍 Fetching product by ID: {}", productId);

                return productQueryRepository.findById(productId)
                                .map(product -> ApiResponse.<ProductResponse>builder()
                                                .status("success")
                                                .message("Product retrieved successfully")
                                                .data(ProductResponse.from(product))
                                                .build())
                                .switchIfEmpty(Mono.defer(() -> {
                                        log.warn("⚠️ Product not found with ID: {}", productId);
                                        return Mono.just(ApiResponse.<ProductResponse>builder()
                                                        .status("error")
                                                        .message("Product not found")
                                                        .data(null)
                                                        .build());
                                }))
                                .onErrorResume(e -> {
                                        log.error("❌ Failed to fetch product by ID: {}", productId, e);
                                        return Mono.just(ApiResponse.<ProductResponse>builder()
                                                        .status("error")
                                                        .message("Failed to fetch product")
                                                        .data(null)
                                                        .build());
                                });
        }
}