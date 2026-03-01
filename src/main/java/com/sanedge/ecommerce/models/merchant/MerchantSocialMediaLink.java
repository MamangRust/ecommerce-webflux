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
@Table(name = "merchant_social_media_links")
public class MerchantSocialMediaLink extends BaseModel {
    @Id
    @Column("merchant_social_id")
    private Long merchantSocialId;

    @Column("merchant_detail_id")
    private Integer merchantDetailId;

    @Column("platform")
    private String platform;

    @Column("url")
    private String url;
}