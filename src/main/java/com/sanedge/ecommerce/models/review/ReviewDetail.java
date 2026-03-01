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
@Table(name = "review_details")
public class ReviewDetail extends BaseModel {
    @Id
    @Column("review_detail_id")
    private Long reviewDetailId;

    @Column("review_id")
    private Integer reviewId;

    @Column("type")
    private String type;

    @Column("url")
    private String url;

    private String caption;
}