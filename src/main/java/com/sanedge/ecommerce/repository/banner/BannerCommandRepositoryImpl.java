package com.sanedge.ecommerce.repository.banner;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.Banner;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class BannerCommandRepositoryImpl implements BannerCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    public Mono<Banner> trashed(Long bannerId) {
        return db.sql("""
                UPDATE banners
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE banner_id = :bannerId AND deleted_at IS NULL
                RETURNING *
            """)
            .bind("bannerId", bannerId)
            .mapProperties(Banner.class)
            .one();
    }

    @Override
    public Mono<Banner> restore(Long bannerId) {
        return db.sql("""
                UPDATE banners
                SET deleted_at = NULL
                WHERE banner_id = :bannerId AND deleted_at IS NOT NULL
                RETURNING *
            """)
            .bind("bannerId", bannerId)
            .mapProperties(Banner.class)
            .one();
    }

    @Override
    public Mono<Boolean> deletePermanent(Long bannerId) {
        return db.sql("""
                DELETE FROM banners
                WHERE banner_id = :bannerId AND deleted_at IS NOT NULL
            """)
            .bind("bannerId", bannerId)
            .fetch()
            .rowsUpdated()
            .map(count -> count > 0);
    }

    @Override
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE banners
                SET deleted_at = NULL
                WHERE deleted_at IS NOT NULL
            """)
            .fetch()
            .rowsUpdated()
            .map(count -> count > 0);
    }

    @Override
    public Mono<Boolean> deleteAllDeleted() {
        return db.sql("""
                DELETE FROM banners
                WHERE deleted_at IS NOT NULL
            """)
            .fetch()
            .rowsUpdated()
            .map(count -> count > 0);
    }
}