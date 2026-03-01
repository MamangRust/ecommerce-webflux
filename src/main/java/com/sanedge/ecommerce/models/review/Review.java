package com.sanedge.ecommerce.models.review;

import com.sanedge.ecommerce.models.BaseModel;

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
@Table(name = "reviews")
public class Review extends BaseModel {
    @Id
    @Column("review_id")
    private Long reviewId;

    @Column("user_id")
    private Integer userId;

    @Column("product_id")
    private Integer productId;

    @Column("name")
    private String name;

    @Column("comment")
    private String comment;

    @Column("rating")
    private Integer rating;
}