package com.sanedge.ecommerce.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Table(name = "shipping_addresses")
public class ShippingAddress extends BaseModel {
    @Id
    @Column("shipping_address_id")
    private Long shippingAddressId;

    @Column("order_id")
    private Integer orderId;

    @Column("alamat")
    private String alamat;

    @Column("provinsi")
    private String provinsi;

    @Column("negara")
    private String negara;

    @Column("kota")
    private String kota;

    @Column("courier")
    private String courier;

    @Column("shipping_method")
    private String shippingMethod;

    @Column("shipping_cost")
    private Integer shippingCost;
}