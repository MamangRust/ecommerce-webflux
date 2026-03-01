package com.sanedge.ecommerce.repository.merchantdetail;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.merchant.MerchantDetail;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MerchantDetailCommandRepositoryImpl
        implements MerchantDetailCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<MerchantDetail> trashed(Long merchantDetailId) {
        return db.sql("""
                UPDATE merchant_details
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE merchant_detail_id = :merchantDetailId
                  AND deleted_at IS NULL
                RETURNING *
            """)
            .bind("merchantDetailId", merchantDetailId)
            .mapProperties(MerchantDetail.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<MerchantDetail> restore(Long merchantDetailId) {
        return db.sql("""
                UPDATE merchant_details
                SET deleted_at = NULL
                WHERE merchant_detail_id = :merchantDetailId
                  AND deleted_at IS NOT NULL
                RETURNING *
            """)
            .bind("merchantDetailId", merchantDetailId)
            .mapProperties(MerchantDetail.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long merchantDetailId) {
        return db.sql("""
                DELETE FROM merchant_details
                WHERE merchant_detail_id = :merchantDetailId
                  AND deleted_at IS NOT NULL
            """)
            .bind("merchantDetailId", merchantDetailId)
            .fetch()
            .rowsUpdated()
            .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE merchant_details
                SET deleted_at = NULL
                WHERE deleted_at IS NOT NULL
            """)
            .fetch()
            .rowsUpdated()
            .map(count -> count > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> deleteAllDeleted() {
        return db.sql("""
                DELETE FROM merchant_details
                WHERE deleted_at IS NOT NULL
            """)
            .fetch()
            .rowsUpdated()
            .map(count -> count > 0);
    }
}