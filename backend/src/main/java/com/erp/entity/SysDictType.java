package com.erp.entity;

import lombok.Data;

import java.util.Date;

@Data
public class SysDictType {
    private Long id;
    private String dictType;
    private String dictName;
    private Integer status;
    private String remark;
    private Date createTime;
    private Date updateTime;
    private Integer deleted;
}
