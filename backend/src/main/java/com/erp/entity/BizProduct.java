package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizProduct extends BaseEntity {
    private Long id;
    private String productCode;
    private String productName;
    private Long categoryId;
    private String spec;
    private String unit;
    private BigDecimal purchasePrice;
    private BigDecimal salePrice;
    private String costMethod;
    private Integer status;
    private String remark;
    private String categoryName;
}
