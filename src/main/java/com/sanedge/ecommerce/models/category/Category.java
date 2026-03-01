package com.sanedge.ecommerce.models.category;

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
@Table(name = "categories")
public class Category extends BaseModel {
    @Id
    @Column("category_id")
    private Long categoryId;

    @Column("name")
    private String name;

    @Column("description")
    private String description;

    @Column("slug_category")
    private String slugCategory;

    @Column("image_category")
    private String imageCategory;
}