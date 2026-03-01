package com.sanedge.ecommerce.models.merchant;

import com.sanedge.ecommerce.domain.requests.merchant.CreateMerchantRequest;
import com.sanedge.ecommerce.domain.requests.merchant.UpdateMerchantRequest;
import com.sanedge.ecommerce.enums.Status;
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
@Table(name = "merchants")
public class Merchant extends BaseModel {
    @Id
    @Column("merchant_id")
    private Long merchantId;

    @Column("user_id")
    private Integer userId;

    @Column("name")
    private String name;

    @Column("description")
    private String description;

    @Column("address")
    private String address;

    @Column("contact_email")
    private String contactEmail;

    @Column("contact_phone")
    private String contactPhone;

    @Column("status") 
    private Status status = Status.PENDING;

    public static Merchant fromCreateRequest(CreateMerchantRequest req) {
        Merchant merchant = new Merchant();
        merchant.setUserId(req.getUserId());
        merchant.setName(req.getName());
        merchant.setDescription(req.getDescription());
        merchant.setAddress(req.getAddress());
        merchant.setContactEmail(req.getContactEmail());
        merchant.setContactPhone(req.getContactPhone());

        try {
            merchant.setStatus(Status.valueOf(req.getStatus().toLowerCase()));
        } catch (IllegalArgumentException e) {
            merchant.setStatus(Status.PENDING);
        }

        return merchant;
    }

    public void updateFromRequest(UpdateMerchantRequest req) {
        this.userId = req.getUserId();
        this.name = req.getName();
        this.description = req.getDescription();
        this.address = req.getAddress();
        this.contactEmail = req.getContactEmail();
        this.contactPhone = req.getContactPhone();

        try {
            this.status = Status.valueOf(req.getStatus().toLowerCase());
        } catch (IllegalArgumentException e) {
            this.setStatus(Status.PENDING);
        }
    }
}