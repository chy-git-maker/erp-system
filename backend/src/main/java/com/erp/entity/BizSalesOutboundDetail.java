package com.erp.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class BizSalesOutboundDetail {
    private Long id;
    private Long outboundId;
    private Long salesOrderDetailId;
    private Long productId;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal amount;
    private String remark;
    private Date createTime;
    private Date updateTime;
    private Integer deleted;
    private String productName;
    private String productCode;
}
