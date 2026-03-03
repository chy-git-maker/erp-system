package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizSalesOutbound extends BaseEntity {
    private Long id;
    private String outboundNo;
    private Long salesOrderId;
    private Long customerId;
    private Long warehouseId;
    private Date outboundDate;
    private BigDecimal totalAmount;
    private String status;
    private String remark;
    private String customerName;
    private String warehouseName;
    private List<BizSalesOutboundDetail> details;
}
