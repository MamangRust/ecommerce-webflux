package com.sanedge.ecommerce.repository.merchantpolicy;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.merchant.MerchantPolicy;

@Repository
public interface MerchantPolicyCommandRepository
                extends R2dbcRepository<MerchantPolicy, Long>, MerchantPolicyCommandRepositoryCustom {

}