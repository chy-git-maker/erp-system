package com.erp.entity;

import lombok.Data;

import java.util.Date;

@Data
public class SysOperationLog {
    private Long id;
    private Long userId;
    private String username;
    private String module;
    private String operation;
    private String method;
    private String requestUrl;
    private String requestMethod;
    private String requestParam;
    private String responseResult;
    private String ip;
    private Integer status;
    private String errorMsg;
    private Long costTime;
    private Date createTime;
}
