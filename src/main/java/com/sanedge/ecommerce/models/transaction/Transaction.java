package com.sanedge.ecommerce.models.transaction;

import com.sanedge.ecommerce.enums.PaymentStatus;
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
@Table(name = "transactions")
public class Transaction extends BaseModel {
    @Id
    @Column("transaction_id")
    private Long transactionId;

    @Column("order_id")
    private Integer orderId;

    @Column("merchant_id")
    private Integer merchantId;

    @Column("payment_method")
    private String paymentMethod;

    @Column("amount")
    private Integer amount;

    @Column("payment_status")
    private PaymentStatus status = PaymentStatus.PENDING;
}