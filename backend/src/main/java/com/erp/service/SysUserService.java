package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.common.PageResult;
import com.erp.entity.SysUser;
import com.erp.mapper.SysUserMapper;
import com.erp.mapper.SysRoleMapper;
import com.erp.util.PasswordUtil;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysRoleMapper sysRoleMapper;

    public PageResult<SysUser> page(int pageNum, int pageSize, String username, String realName, Long deptId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.selectPage(username, realName, deptId, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public SysUser getById(Long id) {
        return sysUserMapper.selectById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(SysUser entity, Long operatorId) {
        if (entity.getUsername() == null || entity.getUsername().trim().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        if (sysUserMapper.selectByUsername(entity.getUsername(), 0) != null) {
            throw new BusinessException("用户名已存在");
        }
        if (entity.getPassword() == null || entity.getPassword().isEmpty()) {
            throw new BusinessException("请填写密码");
        }
        entity.setCreateBy(operatorId);
        entity.setPassword(PasswordUtil.encode(entity.getPassword()));
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        sysUserMapper.insert(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysUser entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        if (entity.getPassword() != null && !entity.getPassword().isEmpty()) {
            entity.setPassword(PasswordUtil.encode(entity.getPassword()));
        } else {
            entity.setPassword(null);
        }
        sysUserMapper.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        sysUserMapper.deleteById(id);
        sysRoleMapper.deleteUserRoleByUserId(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateRoles(Long userId, List<Long> roleIds, Long operatorId) {
        sysRoleMapper.deleteUserRoleByUserId(userId);
        if (roleIds != null) {
            for (Long roleId : roleIds) {
                sysRoleMapper.insertUserRole(userId, roleId);
            }
        }
    }

    public List<Long> getRoleIdsByUserId(Long userId) {
        return sysRoleMapper.selectByUserId(userId).stream().map(r -> r.getId()).collect(java.util.stream.Collectors.toList());
    }
}
