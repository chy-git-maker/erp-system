package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizReconciliation extends BaseEntity {
    private Long id;
    private String reconciliationNo;
    private Long fundAccountId;
    private Date reconciliationDate;
    private BigDecimal systemBalance;
    private BigDecimal actualBalance;
    private BigDecimal diffAmount;
    private String status;
    private String remark;
    private String accountName;
}
