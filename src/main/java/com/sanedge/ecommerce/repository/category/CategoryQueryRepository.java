package com.sanedge.ecommerce.repository.category;

import com.sanedge.ecommerce.models.category.Category;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface CategoryQueryRepository extends R2dbcRepository<Category, Long> {
  @Query("""
          SELECT *
          FROM categories
          WHERE deleted_at IS NULL
            AND (
                  :keyword IS NULL
                  OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(slug_category) LIKE CONCAT('%', LOWER(:keyword), '%')
                )
          ORDER BY created_at DESC
          LIMIT :limit OFFSET :offset
      """)
  Flux<Category> findActiveCategories(
      @Param("keyword") String keyword,
      @Param("limit") int limit,
      @Param("offset") int offset);

  @Query("""
          SELECT COUNT(*)
          FROM categories
          WHERE deleted_at IS NULL
            AND (
                  :keyword IS NULL
                  OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(slug_category) LIKE CONCAT('%', LOWER(:keyword), '%')
                )
      """)
  Mono<Long> countActiveCategories(@Param("keyword") String keyword);

  @Query("""
          SELECT *
          FROM categories
          WHERE deleted_at IS NOT NULL
            AND (
                  :keyword IS NULL
                  OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(slug_category) LIKE CONCAT('%', LOWER(:keyword), '%')
                )
          ORDER BY deleted_at DESC
          LIMIT :limit OFFSET :offset
      """)
  Flux<Category> findTrashedCategories(
      @Param("keyword") String keyword,
      @Param("limit") int limit,
      @Param("offset") int offset);

  @Query("""
          SELECT COUNT(*)
          FROM categories
          WHERE deleted_at IS NOT NULL
            AND (
                  :keyword IS NULL
                  OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(slug_category) LIKE CONCAT('%', LOWER(:keyword), '%')
                )
      """)
  Mono<Long> countTrashedCategories(@Param("keyword") String keyword);

  @Query("""
          SELECT *
          FROM categories
          WHERE (
                  :keyword IS NULL
                  OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(slug_category) LIKE CONCAT('%', LOWER(:keyword), '%')
                )
          ORDER BY created_at DESC
          LIMIT :limit OFFSET :offset
      """)
  Flux<Category> findAllCategories(
      @Param("keyword") String keyword,
      @Param("limit") int limit,
      @Param("offset") int offset);

  @Query("""
          SELECT COUNT(*)
          FROM categories
          WHERE (
                  :keyword IS NULL
                  OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                  OR LOWER(slug_category) LIKE CONCAT('%', LOWER(:keyword), '%')
                )
      """)
  Mono<Long> countAllCategories(@Param("keyword") String keyword);

  @Query("""
          SELECT *
          FROM categories
          WHERE category_id = :categoryId
            AND deleted_at IS NULL
          LIMIT 1
      """)
  Mono<Category> findCategoryById(
      @Param("categoryId") Long categoryId);

}