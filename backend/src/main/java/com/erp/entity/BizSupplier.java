package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizSupplier extends BaseEntity {
    private Long id;
    private String supplierCode;
    private String supplierName;
    private String shortName;
    private String contact;
    private String phone;
    private String address;
    private String taxNo;
    private String bankName;
    private String bankAccount;
    private Integer status;
    private String remark;
}
