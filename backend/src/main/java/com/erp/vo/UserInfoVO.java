package com.erp.vo;

import lombok.Data;

import java.util.List;

@Data
public class UserInfoVO {
    private Long userId;
    private String username;
    private String realName;
    private String avatar;
    private Long deptId;
    private String deptName;
    private List<Long> roles;
    /** 数据权限：1全部 2本部门 3本部门及子部门 4仅本人 5自定义 */
    private Integer dataScope;
    /** 权限标识列表（用于前端按钮级权限控制） */
    private List<String> perms;
    private List<MenuVO> menus;
}
