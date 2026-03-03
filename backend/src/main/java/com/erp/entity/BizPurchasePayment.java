package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizPurchasePayment extends BaseEntity {
    private Long id;
    private String paymentNo;
    private Long supplierId;
    private Date paymentDate;
    private BigDecimal amount;
    private Long fundAccountId;
    private String purchaseOrderIds;
    private String status;
    private String remark;
    private String supplierName;
    private String accountName;
}
