package com.sanedge.ecommerce.repository.shippingaddress;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.ShippingAddress;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ShippingAddressCommandRepositoryImpl implements ShippingAddressCommandRepositoryCustom {

    private final DatabaseClient db;

    @Override
    @Transactional
    public Mono<ShippingAddress> trashed(Long shippingAddressId) {
        return db.sql("""
                    UPDATE shipping_addresses
                    SET deleted_at = CURRENT_TIMESTAMP
                    WHERE shipping_address_id = :id AND deleted_at IS NULL
                    RETURNING *
                """)
                .bind("id", shippingAddressId)
                .mapProperties(ShippingAddress.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<ShippingAddress> restore(Long shippingAddressId) {
        return db.sql("""
                    UPDATE shipping_addresses
                    SET deleted_at = NULL
                    WHERE shipping_address_id = :id AND deleted_at IS NOT NULL
                    RETURNING *
                """)
                .bind("id", shippingAddressId)
                .mapProperties(ShippingAddress.class)
                .one();
    }

    @Override
    @Transactional
    public Mono<Boolean> deletePermanent(Long shippingAddressId) {
        return db.sql("""
                    DELETE FROM shipping_addresses
                    WHERE shipping_address_id = :id AND deleted_at IS NOT NULL
                    RETURNING *
                """)
                .bind("id", shippingAddressId)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }

    @Override
    @Transactional
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                    UPDATE shipping_addresses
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
                    DELETE FROM shipping_addresses
                    WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }
}