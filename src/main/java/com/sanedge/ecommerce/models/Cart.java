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
@Table(name = "carts")
public class Cart extends BaseModel {
    @Id
    @Column("cart_id")
    private Long cartId;

    @Column("user_id")
    private Integer userId;

    @Column("product_id")
    private Integer productId;

    @Column("name")
    private String name;

    @Column("price")
    private Integer price;

    @Column("image")
    private String image;

    @Column("quantity")
    private Integer quantity;

    @Column("weight")
    private Integer weight;
}