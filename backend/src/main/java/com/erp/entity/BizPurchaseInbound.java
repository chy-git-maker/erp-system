package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizPurchaseInbound extends BaseEntity {
    private Long id;
    private String inboundNo;
    private Long purchaseOrderId;
    private Long supplierId;
    private Long warehouseId;
    private Date inboundDate;
    private BigDecimal totalAmount;
    private String status;
    private String remark;
    private String supplierName;
    private String warehouseName;
    private List<BizPurchaseInboundDetail> details;
}
