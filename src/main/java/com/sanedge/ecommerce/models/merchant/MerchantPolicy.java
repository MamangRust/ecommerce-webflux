package com.sanedge.ecommerce.models.merchant;

import com.sanedge.ecommerce.domain.requests.merchantpolicy.CreateMerchantPolicyRequest;
import com.sanedge.ecommerce.domain.requests.merchantpolicy.UpdateMerchantPolicyRequest;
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
@Table(name = "merchant_policies")
public class MerchantPolicy extends BaseModel {
    @Id
    @Column("merchant_policy_id")
    private Long merchantPolicyId;

    @Column("merchant_id")
    private Integer merchantId;

    @Column("policy_type")
    private String policyType;

    @Column("title")
    private String title;

    @Column("description")
    private String description;

    public static MerchantPolicy fromCreateRequest(CreateMerchantPolicyRequest req) {
        MerchantPolicy entity = new MerchantPolicy();
        entity.setMerchantId(req.getMerchantId());
        entity.setPolicyType(req.getPolicyType());
        entity.setTitle(req.getTitle());
        entity.setDescription(req.getDescription());
        return entity;
    }

    public void updateFromRequest(UpdateMerchantPolicyRequest req) {
        this.setPolicyType(req.getPolicyType());
        this.setTitle(req.getTitle());
        this.setDescription(req.getDescription());
    }
}