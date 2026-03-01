package com.sanedge.ecommerce.models.merchant;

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
@Table(name = "merchant_details")
public class MerchantDetail extends BaseModel {
    @Id
    @Column("merchant_detail_id")
    private Long merchantDetailId;

    @Column("merchant_id")
    private Integer merchantId;

    @Column("display_name")
    private String displayName;

    @Column("cover_image_url")
    private String coverImageUrl;

    @Column("logo_url")
    private String logoUrl;

    @Column("short_description")
    private String shortDescription;

    @Column("website_url")
    private String websiteUrl;
}