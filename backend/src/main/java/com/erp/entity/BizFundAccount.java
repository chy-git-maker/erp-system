package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizFundAccount extends BaseEntity {
    private Long id;
    private String accountCode;
    private String accountName;
    private String accountType;
    private String bankName;
    private String bankAccount;
    private BigDecimal balance;
    private Integer status;
    private String remark;
    /** 关联采购付款笔数（列表展示） */
    private Integer paymentCount;
    /** 关联销售收款笔数（列表展示） */
    private Integer receiptCount;
    /** 关联转账笔数（作为转出或转入，列表展示） */
    private Integer transferCount;
    /** 关联对账单笔数（列表展示） */
    private Integer reconciliationCount;
}
