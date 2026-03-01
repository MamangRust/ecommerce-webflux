package com.sanedge.ecommerce.repository.merchantsociallink;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.merchant.MerchantSocialMediaLink;

@Repository
public interface MerchantSocialMediaLinkRepository
        extends R2dbcRepository<MerchantSocialMediaLink, Long>,
        MerchantSocialMediaLinkRepositoryCustom {
}