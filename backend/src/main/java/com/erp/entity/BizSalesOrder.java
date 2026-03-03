package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizSalesOrder extends BaseEntity {
    private Long id;
    private String orderNo;
    private Long customerId;
    private Long warehouseId;
    private Date orderDate;
    private BigDecimal totalAmount;
    private BigDecimal receivedAmount;
    private String status;
    private String remark;
    private String customerName;
    private String warehouseName;
    private List<BizSalesOrderDetail> details;
}
