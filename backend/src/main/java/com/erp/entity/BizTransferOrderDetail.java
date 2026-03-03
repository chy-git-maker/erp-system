package com.erp.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class BizTransferOrderDetail {
    private Long id;
    private Long transferId;
    private Long productId;
    private BigDecimal quantity;
    private String remark;
    private Date createTime;
    private Date updateTime;
    private Integer deleted;
    private String productName;
    private String productCode;
}
