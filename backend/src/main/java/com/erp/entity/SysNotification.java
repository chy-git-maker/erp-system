package com.erp.entity;

import lombok.Data;

import java.util.Date;

@Data
public class SysNotification {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String type;
    private String bizType;
    private String bizId;
    private Integer isRead;
    private Date readTime;
    private Date createTime;
}
