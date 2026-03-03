package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SysRole extends BaseEntity {
    private Long id;
    private String roleCode;
    private String roleName;
    private Integer dataScope;
    private Integer sortOrder;
    private Integer status;
    private String remark;
}
