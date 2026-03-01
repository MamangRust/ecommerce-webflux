package com.sanedge.ecommerce.repository.merchantaward;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.merchant.MerchantCertificationAndAward;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MerchantAwardCommandRepositoryImpl
        implements MerchantAwardCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<MerchantCertificationAndAward> trashed(Long merchantCertificationId) {
        return db.sql("""
                UPDATE merchant_certifications_and_awards
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE merchant_certification_id = :merchantCertificationId
                  AND deleted_at IS NULL
                RETURNING *
            """)
            .bind("merchantCertificationId", merchantCertificationId)
            .mapProperties(MerchantCertificationAndAward.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<MerchantCertificationAndAward> restore(Long merchantCertificationId) {
        return db.sql("""
                UPDATE merchant_certifications_and_awards
                SET deleted_at = NULL
                WHERE merchant_certification_id = :merchantCertificationId
                  AND deleted_at IS NOT NULL
                RETURNING *
            """)
            .bind("merchantCertificationId", merchantCertificationId)
            .mapProperties(MerchantCertificationAndAward.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long merchantCertificationId) {
        return db.sql("""
                DELETE FROM merchant_certifications_and_awards
                WHERE merchant_certification_id = :merchantCertificationId
                  AND deleted_at IS NOT NULL
            """)
            .bind("merchantCertificationId", merchantCertificationId)
            .fetch()
            .rowsUpdated()
            .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE merchant_certifications_and_awards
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
                DELETE FROM merchant_certifications_and_awards
                WHERE deleted_at IS NOT NULL
            """)
            .fetch()
            .rowsUpdated()
            .map(count -> count > 0);
    }
}