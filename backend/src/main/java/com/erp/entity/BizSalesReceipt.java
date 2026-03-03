package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizSalesReceipt extends BaseEntity {
    private Long id;
    private String receiptNo;
    private Long customerId;
    private Date receiptDate;
    private BigDecimal amount;
    private Long fundAccountId;
    private String salesOrderIds;
    private String status;
    private String remark;
    private String customerName;
    private String accountName;
}
