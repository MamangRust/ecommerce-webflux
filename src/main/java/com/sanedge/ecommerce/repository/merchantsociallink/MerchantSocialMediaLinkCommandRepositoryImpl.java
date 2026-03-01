package com.sanedge.ecommerce.repository.merchantsociallink;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.merchant.MerchantSocialMediaLink;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MerchantSocialMediaLinkCommandRepositoryImpl implements MerchantSocialMediaLinkRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<MerchantSocialMediaLink> trashed(Long merchantSocialId) {
        return db.sql("""
                    UPDATE merchant_social_media_links
                    SET deleted_at = CURRENT_TIMESTAMP
                    WHERE merchant_social_id = :merchantSocialId AND deleted_at IS NULL
                    RETURNING *
                """)
                .bind("merchantSocialId", merchantSocialId)
                .mapProperties(MerchantSocialMediaLink.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<MerchantSocialMediaLink> restore(Long merchantSocialId) {
        return db.sql("""
                    UPDATE merchant_social_media_links
                    SET deleted_at = NULL
                    WHERE merchant_social_id = :merchantSocialId AND deleted_at IS NOT NULL
                    RETURNING *
                """)
                .bind("merchantSocialId", merchantSocialId)
                .mapProperties(MerchantSocialMediaLink.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long merchantSocialId) {
        return db.sql("""
                    DELETE FROM merchant_social_media_links
                    WHERE merchant_social_id = :merchantSocialId AND deleted_at IS NOT NULL
                """)
                .bind("merchantSocialId", merchantSocialId)
                .fetch()
                .rowsUpdated()
                .map(rows -> rows > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                    UPDATE merchant_social_media_links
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
                    DELETE FROM merchant_social_media_links
                    WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }

    @Override
    @Transactional
    public Mono<MerchantSocialMediaLink> findByMerchantDetailIdAndPlatform(Integer merchantDetailId,
            String platform) {
        return db.sql("""
                    SELECT * FROM merchant_social_media_links
                    WHERE merchant_detail_id = :merchantDetailId
                    AND platform = :platform
                    AND deleted_at IS NULL
                """)
                .bind("merchantDetailId", merchantDetailId)
                .bind("platform", platform)
                .mapProperties(MerchantSocialMediaLink.class)
                .one(); 
    }
}