package com.sanedge.ecommerce.repository.merchantpolicy;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.merchant.MerchantPolicy;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MerchantPolicyCommandRepositoryImpl implements MerchantPolicyCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<MerchantPolicy> trashed(Long merchantPolicyId) {
        return db.sql("""
                UPDATE merchant_policies
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE merchant_policy_id = :id AND deleted_at IS NULL
                RETURNING *
                """)
                .bind("id", merchantPolicyId)
                .mapProperties(MerchantPolicy.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<MerchantPolicy> restore(Long merchantPolicyId) {
        return db.sql("""
                UPDATE merchant_policies
                SET deleted_at = NULL
                WHERE merchant_policy_id = :id AND deleted_at IS NOT NULL
                RETURNING *
                """)
                .bind("id", merchantPolicyId)
                .mapProperties(MerchantPolicy.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long merchantPolicyId) {
        return db.sql("""
                DELETE FROM merchant_policies
                WHERE merchant_policy_id = :id AND deleted_at IS NOT NULL
                """)
                .bind("id", merchantPolicyId)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE merchant_policies
                SET deleted_at = NULL
                WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> deleteAllDeleted() {
        return db.sql("""
                DELETE FROM merchant_policies
                WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }
}