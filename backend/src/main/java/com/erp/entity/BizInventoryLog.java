package com.erp.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class BizInventoryLog {
    private Long id;
    private Long warehouseId;
    private Long productId;
    private String bizType;
    private String bizNo;
    private Long bizDetailId;
    private BigDecimal quantityChange;
    private BigDecimal quantityAfter;
    private BigDecimal costPrice;
    private BigDecimal amountChange;
    private BigDecimal amountAfter;
    private Date bizDate;
    private Date createTime;
    private String warehouseName;
    private String productName;
    private String productCode;
    /** 关联业务单号：采购入库为采购订单号，销售出库为销售订单号，调拨入/调拨出为调拨单号 */
    private String relatedOrderNo;
}
