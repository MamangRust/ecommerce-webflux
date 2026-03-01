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
@Table(name = "sliders")
public class Slider extends BaseModel {
    @Id
    @Column("slider_id")
    private Long sliderId;

    @Column("name")
    private String name;

    @Column("image")
    private String image;
}