package com.sanedge.ecommerce.repository.shippingaddress;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.ShippingAddress;

@Repository
public interface ShippingAddressCommandRepository
                extends R2dbcRepository<ShippingAddress, Long>, ShippingAddressCommandRepositoryCustom {

}