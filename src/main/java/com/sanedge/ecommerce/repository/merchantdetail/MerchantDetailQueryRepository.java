package com.sanedge.ecommerce.repository.merchantdetail;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.merchant.MerchantDetail;

@Repository
public interface MerchantDetailQueryRepository
                extends R2dbcRepository<MerchantDetail, Long>, MerchantDetailQueryRepositoryCustom {

}
