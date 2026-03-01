package com.sanedge.ecommerce.repository.product;

import com.sanedge.ecommerce.models.Product;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ProductQueryRepository extends R2dbcRepository<Product, Long> {
        @Query("""
                        SELECT *
                        FROM products
                        WHERE deleted_at IS NULL
                          AND (:keyword IS NULL
                              OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(slug_product) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        ORDER BY created_at DESC
                        LIMIT :limit OFFSET :offset
                        """)
        Flux<Product> findProducts(@Param("keyword") String keyword,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                        SELECT COUNT(*)
                        FROM products
                        WHERE deleted_at IS NULL
                          AND (:keyword IS NULL
                              OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(slug_product) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countProducts(@Param("keyword") String keyword);

        @Query("""
                        SELECT *
                        FROM products
                        WHERE deleted_at IS NULL
                          AND (:keyword IS NULL
                              OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(slug_product) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        ORDER BY created_at DESC
                        LIMIT :limit OFFSET :offset
                        """)
        Flux<Product> findActiveProducts(@Param("keyword") String keyword,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                        SELECT COUNT(*)
                        FROM products
                        WHERE deleted_at IS NULL
                          AND (:keyword IS NULL
                              OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(slug_product) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countActiveProducts(@Param("keyword") String keyword);

        @Query("""
                        SELECT *
                        FROM products
                        WHERE deleted_at IS NOT NULL
                          AND (:keyword IS NULL
                              OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(slug_product) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        ORDER BY deleted_at DESC
                        LIMIT :limit OFFSET :offset
                        """)
        Flux<Product> findTrashedProducts(@Param("keyword") String keyword,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                        SELECT COUNT(*)
                        FROM products
                        WHERE deleted_at IS NOT NULL
                          AND (:keyword IS NULL
                              OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                              OR LOWER(slug_product) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countTrashedProducts(@Param("keyword") String keyword);

        @Query("""
                            SELECT *
                            FROM products
                            WHERE deleted_at IS NULL
                              AND merchant_id = :merchantId
                              AND (:categoryId IS NULL OR category_id = :categoryId)
                              AND (:minPrice IS NULL OR price >= :minPrice)
                              AND (:maxPrice IS NULL OR price <= :maxPrice)
                              AND (:keyword IS NULL
                                  OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                  OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')))
                            ORDER BY created_at DESC
                            LIMIT :limit OFFSET :offset
                        """)
        Flux<Product> findProductsByMerchant(
                        @Param("merchantId") Integer merchantId,
                        @Param("keyword") String keyword,
                        @Param("categoryId") Integer categoryId,
                        @Param("minPrice") Integer minPrice,
                        @Param("maxPrice") Integer maxPrice,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                            SELECT COUNT(*)
                            FROM products
                            WHERE deleted_at IS NULL
                              AND merchant_id = :merchantId
                              AND (:categoryId IS NULL OR category_id = :categoryId)
                              AND (:minPrice IS NULL OR price >= :minPrice)
                              AND (:maxPrice IS NULL OR price <= :maxPrice)
                              AND (:keyword IS NULL
                                  OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                  OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countProductsByMerchant(
                        @Param("merchantId") Integer merchantId,
                        @Param("keyword") String keyword,
                        @Param("categoryId") Integer categoryId,
                        @Param("minPrice") Integer minPrice,
                        @Param("maxPrice") Integer maxPrice);

        @Query("""
                            SELECT p.*
                            FROM products p
                            JOIN categories c ON p.category_id = c.category_id
                            WHERE p.deleted_at IS NULL
                              AND LOWER(c.name) = LOWER(:categoryName)
                              AND (:minPrice IS NULL OR p.price >= :minPrice)
                              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
                              AND (:keyword IS NULL
                                  OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                  OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
                            ORDER BY p.created_at DESC
                            LIMIT :limit OFFSET :offset
                        """)
        Flux<Product> findProductsByCategoryName(
                        @Param("categoryName") String categoryName,
                        @Param("keyword") String keyword,
                        @Param("minPrice") Integer minPrice,
                        @Param("maxPrice") Integer maxPrice,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                            SELECT COUNT(p.*)
                            FROM products p
                            JOIN categories c ON p.category_id = c.category_id
                            WHERE p.deleted_at IS NULL
                              AND LOWER(c.name) = LOWER(:categoryName)
                              AND (:minPrice IS NULL OR p.price >= :minPrice)
                              AND (:maxPrice IS NULL OR p.price <= :maxPrice)
                              AND (:keyword IS NULL
                                  OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                  OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countProductsByCategoryName(
                        @Param("categoryName") String categoryName,
                        @Param("keyword") String keyword,
                        @Param("minPrice") Integer minPrice,
                        @Param("maxPrice") Integer maxPrice);

        @Query("""
                        SELECT *
                        FROM products
                        WHERE product_id = :productId
                          AND deleted_at IS NULL
                        """)
        Mono<Product> findProductById(@Param("productId") Long productId);
}