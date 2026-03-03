package com.erp.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品订单追踪：通过采购订单、销售订单追踪商品出入库记录（只读视图）
 */
@Data
public class ProductTrackingRecord {
    private Long productId;
    private String productCode;
    private String productName;
    /** 类型：purchase_inbound 采购入库 / sales_outbound 销售出库 */
    private String orderType;
    private String purchaseOrderNo;
    private String salesOrderNo;
    private String bizNo;
    private BigDecimal quantity;
    private BigDecimal amount;
    private Date bizDate;
    private String warehouseName;
}
