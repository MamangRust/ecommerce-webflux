package com.sanedge.ecommerce.repository.category.statsbyid;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.category.CategoriesMonthPrice;
import com.sanedge.ecommerce.models.category.CategoriesYearPrice;
import com.sanedge.ecommerce.models.category.Category;

import reactor.core.publisher.Flux;

@Repository
public interface CategoryPriceByIdRepository extends R2dbcRepository<Category, Long> {
    @Query(value = """
            WITH date_range AS (
                SELECT
                    date_trunc('year', make_date(:year, 1, 1)) AS start_date,
                    date_trunc('year', make_date(:year, 1, 1)) + interval '1 year' - interval '1 day' AS end_date
            ),
            monthly_category_stats AS (
                SELECT
                    c.category_id,
                    c.name AS category_name,
                    date_trunc('month', o.created_at) AS activity_month,
                    COUNT(DISTINCT o.order_id) AS order_count,
                    SUM(oi.quantity) AS items_sold,
                    COALESCE(SUM(o.total_price), 0)::bigint AS totalRevenue
                FROM
                    orders o
                JOIN
                    order_items oi ON o.order_id = oi.order_id
                JOIN
                    products p ON oi.product_id = p.product_id
                JOIN
                    categories c ON p.category_id = c.category_id
                WHERE
                    o.deleted_at IS NULL
                    AND oi.deleted_at IS NULL
                    AND p.deleted_at IS NULL
                    AND c.deleted_at IS NULL
                    AND c.category_id = :categoryId
                    AND o.created_at BETWEEN (SELECT start_date FROM date_range)
                                        AND (SELECT end_date FROM date_range)
                GROUP BY
                    c.category_id, c.name, activity_month
            )
            SELECT
                TO_CHAR(mcs.activity_month, 'Mon') AS month,
                mcs.category_id AS categoryId,
                mcs.category_name AS categoryName,
                mcs.order_count AS orderCount,
                mcs.items_sold AS itemsSold,
                mcs.total_revenue AS totalRevenue
            FROM
                monthly_category_stats mcs
            ORDER BY
                mcs.activity_month, mcs.total_revenue DESC
            """)
    Flux<CategoriesMonthPrice> findMonthlyCategoryStatsById(
            @Param("categoryId") Integer categoryId,
            @Param("year") Integer year);

    @Query(value = """
                WITH last_five_years AS (
                    SELECT
                        c.category_id,
                        c.name AS category_name,
                        EXTRACT(YEAR FROM o.created_at)::text AS year,
                        COUNT(DISTINCT o.order_id) AS order_count,
                        SUM(oi.quantity) AS items_sold,
                        COALESCE(SUM(o.total_price), 0)::bigint AS totalRevenue,
                        COUNT(DISTINCT oi.product_id) AS unique_products_sold
                    FROM
                        orders o
                    JOIN
                        order_items oi ON o.order_id = oi.order_id
                    JOIN
                        products p ON oi.product_id = p.product_id
                    JOIN
                        categories c ON p.category_id = c.category_id
                    WHERE
                        o.deleted_at IS NULL
                        AND oi.deleted_at IS NULL
                        AND p.deleted_at IS NULL
                        AND c.deleted_at IS NULL
                        AND c.category_id = :categoryId
                        AND EXTRACT(YEAR FROM o.created_at) BETWEEN (:year - 4) AND :year
                    GROUP BY
                        c.category_id, c.name, EXTRACT(YEAR FROM o.created_at)
                )
                SELECT
                year AS year,
                category_id AS categoryId,
                category_name AS categoryName,
                order_count AS orderCount,
                items_sold AS itemsSold,
                total_revenue AS totalRevenue,
                unique_products_sold AS uniqueProductsSold
            FROM
                last_five_years
            ORDER BY
                year, total_revenue DESC
                """)
    Flux<CategoriesYearPrice> findYearlyCategoryStatsById(
            @Param("categoryId") Integer categoryId,
            @Param("year") Integer year);
}
