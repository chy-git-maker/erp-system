package com.erp.entity;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class BizProductCategory {
    private Long id;
    private Long parentId;
    private String categoryName;
    private Integer sortOrder;
    private Integer status;
    private Date createTime;
    private Date updateTime;
    private Integer deleted;
    private List<BizProductCategory> children;
}
