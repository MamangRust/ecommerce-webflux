package com.sanedge.ecommerce.repository.merchantbusiness;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.merchant.MerchantBusinessInformation;

@Repository
public interface MerchantBusinessCommandRepository
                extends R2dbcRepository<MerchantBusinessInformation, Long>,
                MerchantBusinessCommandRepositoryCustom {
}
