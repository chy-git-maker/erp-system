package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizWarehouse extends BaseEntity {
    private Long id;
    private String warehouseCode;
    private String warehouseName;
    private String address;
    private Long keeperId;
    private Integer status;
    private String remark;
}
