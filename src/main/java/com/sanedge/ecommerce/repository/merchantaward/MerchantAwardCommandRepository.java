package com.sanedge.ecommerce.repository.merchantaward;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.merchant.MerchantCertificationAndAward;

@Repository
public interface MerchantAwardCommandRepository
        extends R2dbcRepository<MerchantCertificationAndAward, Long>,
        MerchantAwardCommandRepositoryCustom {
}