package com.sanedge.ecommerce.repository.merchantbusiness;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.merchant.MerchantBusinessInformation;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MerchantBusinessCommandRepositoryImpl
        implements MerchantBusinessCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<MerchantBusinessInformation> trashed(Integer merchantBusinessInfoId) {
        return db.sql("""
                UPDATE merchant_business_information
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE merchant_business_info_id = :merchantBusinessInfoId
                  AND deleted_at IS NULL
                RETURNING *
            """)
            .bind("merchantBusinessInfoId", merchantBusinessInfoId)
            .mapProperties(MerchantBusinessInformation.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<MerchantBusinessInformation> restore(Integer merchantBusinessInfoId) {
        return db.sql("""
                UPDATE merchant_business_information
                SET deleted_at = NULL
                WHERE merchant_business_info_id = :merchantBusinessInfoId
                  AND deleted_at IS NOT NULL
                RETURNING *
            """)
            .bind("merchantBusinessInfoId", merchantBusinessInfoId)
            .mapProperties(MerchantBusinessInformation.class)
            .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Integer merchantBusinessInfoId) {
        return db.sql("""
                DELETE FROM merchant_business_information
                WHERE merchant_business_info_id = :merchantBusinessInfoId
                  AND deleted_at IS NOT NULL
            """)
            .bind("merchantBusinessInfoId", merchantBusinessInfoId)
            .fetch()
            .rowsUpdated()
            .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE merchant_business_information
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
                DELETE FROM merchant_business_information
                WHERE deleted_at IS NOT NULL
            """)
            .fetch()
            .rowsUpdated()
            .map(count -> count > 0);
    }
}