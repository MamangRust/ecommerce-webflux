package com.sanedge.ecommerce.repository.shippingaddress;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.ShippingAddress;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ShippingAddressQueryRepository extends R2dbcRepository<ShippingAddress, Long> {
        @Query("""
                            SELECT *
                            FROM shipping_addresses
                            WHERE deleted_at IS NULL
                              AND (:keyword IS NULL OR LOWER(kota) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(provinsi) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(negara) LIKE LOWER(CONCAT('%', :keyword, '%')))
                            ORDER BY created_at DESC
                            LIMIT :limit OFFSET :offset
                        """)
        Flux<ShippingAddress> findShippingAddresses(
                        @Param("keyword") String keyword,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                            SELECT *
                            FROM shipping_addresses
                            WHERE deleted_at IS NULL
                              AND (:keyword IS NULL OR LOWER(kota) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(provinsi) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(negara) LIKE LOWER(CONCAT('%', :keyword, '%')))
                            ORDER BY created_at DESC
                            LIMIT :limit OFFSET :offset
                        """)
        Flux<ShippingAddress> findActiveShippingAddresses(
                        @Param("keyword") String keyword,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                            SELECT *
                            FROM shipping_addresses
                            WHERE deleted_at IS NOT NULL
                              AND (:keyword IS NULL OR LOWER(kota) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(provinsi) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(negara) LIKE LOWER(CONCAT('%', :keyword, '%')))
                            ORDER BY deleted_at DESC
                            LIMIT :limit OFFSET :offset
                        """)
        Flux<ShippingAddress> findTrashedShippingAddresses(
                        @Param("keyword") String keyword,
                        @Param("limit") int limit,
                        @Param("offset") int offset);


        @Query("""
                            SELECT COUNT(*)
                            FROM shipping_addresses
                            WHERE deleted_at IS NULL
                              AND (:keyword IS NULL OR LOWER(kota) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(provinsi) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(negara) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countAllShippingAddresses(@Param("keyword") String keyword);

        @Query("""
                            SELECT COUNT(*)
                            FROM shipping_addresses
                            WHERE deleted_at IS NULL
                              AND (:keyword IS NULL OR LOWER(kota) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(provinsi) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(negara) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countActiveShippingAddresses(@Param("keyword") String keyword);

        @Query("""
                            SELECT COUNT(*)
                            FROM shipping_addresses
                            WHERE deleted_at IS NOT NULL
                              AND (:keyword IS NULL OR LOWER(kota) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(provinsi) LIKE LOWER(CONCAT('%', :keyword, '%'))
                                OR LOWER(negara) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countTrashedShippingAddresses(@Param("keyword") String keyword);


        @Query("SELECT * FROM shipping_addresses WHERE shipping_address_id = :id AND deleted_at IS NULL")
        Mono<ShippingAddress> findByIdNative(@Param("id") Long id);

        @Query("SELECT * FROM shipping_addresses WHERE order_id = :orderId AND deleted_at IS NULL")
        Mono<ShippingAddress> findByOrderId(@Param("orderId") Integer orderId);

}