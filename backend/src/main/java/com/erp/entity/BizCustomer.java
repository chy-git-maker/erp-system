package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BizCustomer extends BaseEntity {
    private Long id;
    private String customerCode;
    private String customerName;
    private String shortName;
    private String contact;
    private String phone;
    private String address;
    private String taxNo;
    private String bankName;
    private String bankAccount;
    private Long salesmanId;
    private Integer status;
    private String remark;
}
