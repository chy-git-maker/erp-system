package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizFundTransfer extends BaseEntity {
    private Long id;
    private String transferNo;
    private Long outAccountId;
    private Long inAccountId;
    private BigDecimal amount;
    private Date transferDate;
    private String status;
    private String remark;
    private String outAccountName;
    private String inAccountName;
}
