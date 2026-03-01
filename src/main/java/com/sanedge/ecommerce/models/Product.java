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
@Table(name = "products")
public class Product extends BaseModel {
    @Id
    @Column("product_id")
    private Long productId;

    @Column("merchant_id")
    private Integer merchantId;

    @Column("category_id")
    private Integer categoryId;

    @Column("name")
    private String name;

    @Column("description") 
    private String description;

    @Column("price")
    private Integer price;

    @Column("count_in_stock")
    private Integer countInStock;

    private String brand;

    private Integer weight;

    private Float rating;

    @Column("slug_product")
    private String slugProduct;

    @Column("image_product")
    private String imageProduct;
}