package com.sanedge.ecommerce.models.merchant;

import com.sanedge.ecommerce.domain.requests.merchantbusiness.CreateMerchantBusinessRequest;
import com.sanedge.ecommerce.domain.requests.merchantbusiness.UpdateMerchantBusinessRequest;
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
@Table(name = "merchant_business_information")
public class MerchantBusinessInformation extends BaseModel {
    @Id
    @Column("merchant_business_info_id")
    private Long merchantBusinessInfoId;

    @Column("merchant_id")
    private Integer merchantId;

    @Column("business_type")
    private String businessType;

    @Column("tax_id")
    private String taxId;

    @Column("established_year")
    private Integer establishedYear;

    @Column("number_of_employees")
    private Integer numberOfEmployees;

    @Column("website_url")
    private String websiteUrl;

    public static MerchantBusinessInformation fromCreateRequest(CreateMerchantBusinessRequest req) {
        MerchantBusinessInformation mbi = new MerchantBusinessInformation();
        mbi.setMerchantId(req.getMerchantId());
        mbi.setBusinessType(req.getBusinessType());
        mbi.setTaxId(req.getTaxId());
        mbi.setEstablishedYear(req.getEstablishedYear());
        mbi.setNumberOfEmployees(req.getNumberOfEmployees());
        mbi.setWebsiteUrl(req.getWebsiteUrl());
        return mbi;
    }

    public static MerchantBusinessInformation fromUpdateRequest(UpdateMerchantBusinessRequest req) {
        MerchantBusinessInformation mbi = new MerchantBusinessInformation();
        mbi.setMerchantBusinessInfoId(req.getMerchantBusinessInfoId().longValue());
        mbi.setBusinessType(req.getBusinessType());
        mbi.setTaxId(req.getTaxId());
        mbi.setEstablishedYear(req.getEstablishedYear());
        mbi.setNumberOfEmployees(req.getNumberOfEmployees());
        mbi.setWebsiteUrl(req.getWebsiteUrl());
        return mbi;
    }
}