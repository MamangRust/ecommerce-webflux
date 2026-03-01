package com.sanedge.ecommerce.repository.merchant;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.merchant.Merchant;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MerchantCommandRepositoryImpl implements MerchantCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<Merchant> trashed(Long merchantId) {
        return db.sql("""
                UPDATE merchants
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE merchant_id = :merchantId AND deleted_at IS NULL
                RETURNING *
            """)
            .bind("merchantId", merchantId)
            .mapProperties(Merchant.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<Merchant> restore(Long merchantId) {
        return db.sql("""
                UPDATE merchants
                SET deleted_at = NULL
                WHERE merchant_id = :merchantId AND deleted_at IS NOT NULL
                RETURNING *
            """)
            .bind("merchantId", merchantId)
            .mapProperties(Merchant.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long merchantId) {
        return db.sql("""
                DELETE FROM merchants
                WHERE merchant_id = :merchantId
                  AND deleted_at IS NOT NULL
            """)
            .bind("merchantId", merchantId)
            .fetch()
            .rowsUpdated()
            .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE merchants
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
                DELETE FROM merchants
                WHERE deleted_at IS NOT NULL
            """)
            .fetch()
            .rowsUpdated()
            .map(count -> count > 0);
    }
}