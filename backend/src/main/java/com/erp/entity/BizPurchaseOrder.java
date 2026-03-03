package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizPurchaseOrder extends BaseEntity {
    private Long id;
    private String orderNo;
    private Long supplierId;
    private Long warehouseId;
    private Date orderDate;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    /** 采购入库已确认金额汇总（采购付款可付金额以此为准） */
    private BigDecimal inboundTotalAmount;
    private String status;
    private String remark;
    private String supplierName;
    private String warehouseName;
    private List<BizPurchaseOrderDetail> details;
}
