package com.erp.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class BizFundFlow {
    private Long id;
    private String flowNo;
    private Long fundAccountId;
    private String flowType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String bizType;
    private String bizNo;
    private Long bizId;
    private Long oppositeAccountId;
    private Date flowDate;
    private String remark;
    private Long createBy;
    private Date createTime;
    private String accountName;
    /** 关联订单号：采购付款时为采购订单号(多个逗号分隔)，销售收款时为销售订单号 */
    private String relatedOrderNo;
}
