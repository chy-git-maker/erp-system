package com.erp.entity;

import lombok.Data;

import java.util.Date;

@Data
public class SysConfig {
    private Long id;
    private String configKey;
    private String configValue;
    private String configName;
    private String remark;
    private Date createTime;
    private Date updateTime;
    private Integer deleted;
}
