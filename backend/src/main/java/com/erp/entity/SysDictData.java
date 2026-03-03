package com.erp.entity;

import lombok.Data;

import java.util.Date;

@Data
public class SysDictData {
    private Long id;
    private String dictType;
    private String dictLabel;
    private String dictValue;
    private Integer sortOrder;
    private Integer status;
    private String remark;
    private Date createTime;
    private Date updateTime;
    private Integer deleted;
}
