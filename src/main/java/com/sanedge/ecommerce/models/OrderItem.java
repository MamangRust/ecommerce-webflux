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
@Table(name = "order_items")
public class OrderItem extends BaseModel {
    @Id
    @Column("order_item_id")
    private Long orderItemId;

    @Column("order_id")
    private Integer orderId;

    @Column("product_id")
    private Integer productId;

    @Column("quantity")
    private Integer quantity;

    @Column("price")
    private Integer price;
}