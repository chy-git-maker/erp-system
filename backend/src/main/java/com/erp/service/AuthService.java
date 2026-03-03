package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.entity.SysRole;
import com.erp.entity.SysUser;
import com.erp.mapper.SysMenuMapper;
import com.erp.mapper.SysUserMapper;
import com.erp.util.JwtUtil;
import com.erp.util.PasswordUtil;
import com.erp.vo.LoginVO;
import com.erp.vo.UserInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.erp.mapper.SysMenuMapper;
import com.erp.mapper.SysRoleMapper;
import com.erp.mapper.SysUserMapper;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysMenuMapper sysMenuMapper;
    @Autowired
    private SysRoleMapper sysRoleMapper;
    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, Object> login(LoginVO vo, HttpServletRequest request) {
        SysUser user = sysUserMapper.selectByUsername(vo.getUsername(), 0);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已禁用");
        }
        if (!PasswordUtil.matches(vo.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("userId", user.getId());
        map.put("username", user.getUsername());
        map.put("realName", user.getRealName());
        return map;
    }

    public UserInfoVO getUserInfo(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        UserInfoVO vo = new UserInfoVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setDeptId(user.getDeptId());
        vo.setDeptName(user.getDeptName());
        List<SysRole> roles = sysRoleMapper.selectByUserId(userId);
        List<Long> roleIds = roles.stream().map(SysRole::getId).collect(Collectors.toList());
        vo.setRoles(roleIds);
        vo.setDataScope(getEffectiveDataScope(roles));
        List<com.erp.entity.SysMenu> menus = roles.isEmpty()
                ? Collections.emptyList()
                : sysMenuMapper.selectByRoleIds(roleIds);
        vo.setMenus(buildMenuTree(menus, 0L));
        vo.setPerms(collectPerms(menus));
        return vo;
    }

    private List<String> collectPerms(List<com.erp.entity.SysMenu> list) {
        List<String> perms = new ArrayList<>();
        if (list == null) return perms;
        for (com.erp.entity.SysMenu m : list) {
            if (m.getPerms() != null && !m.getPerms().isEmpty()) perms.add(m.getPerms());
        }
        return perms;
    }

    /** 取用户所有角色中最严格的数据权限：1全部 2本部门 3本部门及子部门 4仅本人 5自定义，数值越小权限越大 */
    public int getEffectiveDataScope(Long userId) {
        List<SysRole> roles = sysRoleMapper.selectByUserId(userId);
        return getEffectiveDataScope(roles);
    }

    private int getEffectiveDataScope(List<SysRole> roles) {
        if (roles == null || roles.isEmpty()) return 1;
        return roles.stream()
                .mapToInt(r -> r.getDataScope() != null ? r.getDataScope() : 1)
                .min()
                .orElse(1);
    }

    private List<com.erp.vo.MenuVO> buildMenuTree(List<com.erp.entity.SysMenu> list, Long parentId) {
        return list.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .map(m -> {
                    com.erp.vo.MenuVO v = new com.erp.vo.MenuVO();
                    v.setId(m.getId());
                    v.setParentId(m.getParentId());
                    v.setName(m.getMenuName());
                    v.setPath(m.getPath());
                    v.setComponent(m.getComponent());
                    v.setIcon(m.getIcon());
                    v.setChildren(buildMenuTree(list, m.getId()));
                    return v;
                })
                .collect(Collectors.toList());
    }
}
