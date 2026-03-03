package com.erp.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class BizInventory {
    private Long id;
    private Long warehouseId;
    private Long productId;
    private BigDecimal quantity;
    private BigDecimal costPrice;
    private BigDecimal amount;
    private BigDecimal lockQuantity;
    private Date createTime;
    private Date updateTime;
    private String warehouseName;
    private String productName;
    private String productCode;
    private String unit;
}
