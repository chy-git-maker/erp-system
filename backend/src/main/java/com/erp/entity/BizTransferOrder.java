package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizTransferOrder extends BaseEntity {
    private Long id;
    private String transferNo;
    private Long outWarehouseId;
    private Long inWarehouseId;
    private Date transferDate;
    private String status;
    private String remark;
    private String outWarehouseName;
    private String inWarehouseName;
    private List<BizTransferOrderDetail> details;
}
