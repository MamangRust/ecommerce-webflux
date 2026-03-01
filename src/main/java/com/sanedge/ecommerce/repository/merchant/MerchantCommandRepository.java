package com.sanedge.ecommerce.repository.merchant;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.merchant.Merchant;

@Repository
public interface MerchantCommandRepository extends R2dbcRepository<Merchant, Long>, MerchantCommandRepositoryCustom {

}
