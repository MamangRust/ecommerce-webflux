package com.sanedge.ecommerce.models.merchant;

import java.time.LocalDate;

import com.sanedge.ecommerce.domain.requests.merchantawrd.CreateMerchantAwardRequest;
import com.sanedge.ecommerce.domain.requests.merchantawrd.UpdateMerchantAwardRequest;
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
@Table(name = "merchant_certifications_and_awards")
public class MerchantCertificationAndAward extends BaseModel {
    @Id
    @Column("merchant_certification_id")
    private Long merchantCertificationId;

    @Column("merchant_id")
    private Integer merchantId;

    @Column("title")
    private String title;

    @Column("description")
    private String description;

    @Column("issued_by")
    private String issuedBy;

    @Column("issue_date")
    private LocalDate issueDate;

    @Column("expiry_date")
    private LocalDate expiryDate;

    @Column("certificate_url")
    private String certificateUrl;

    public static MerchantCertificationAndAward fromCreateRequest(CreateMerchantAwardRequest req) {
        MerchantCertificationAndAward award = new MerchantCertificationAndAward();
        award.setMerchantId(req.getMerchantId());
        award.setTitle(req.getTitle());
        award.setDescription(req.getDescription());
        award.setIssuedBy(req.getIssuedBy());
        award.setIssueDate(parseDate(req.getIssueDate()));
        award.setExpiryDate(parseDate(req.getExpiryDate()));
        award.setCertificateUrl(req.getCertificateUrl());
        return award;
    }

    public void updateFromRequest(UpdateMerchantAwardRequest req) {
        this.title = req.getTitle();
        this.description = req.getDescription();
        this.issuedBy = req.getIssuedBy();
        this.issueDate = parseDate(req.getIssueDate());
        this.expiryDate = parseDate(req.getExpiryDate());
        this.certificateUrl = req.getCertificateUrl();
    }

    private static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank())
            return null;
        return LocalDate.parse(dateStr);
    }
}