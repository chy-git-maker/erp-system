package com.erp.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SysUser extends BaseEntity {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private Long deptId;
    private String phone;
    private String email;
    private String avatar;
    private Integer status;
    private String deptName;
}
