package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.common.PageResult;
import com.erp.entity.SysRole;
import com.erp.mapper.SysRoleMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    public PageResult<SysRole> page(int pageNum, int pageSize, String roleCode, String roleName, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.selectPage(roleCode, roleName, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public List<SysRole> listAll() {
        return sysRoleMapper.selectPage(null, null, 1);
    }

    public SysRole getById(Long id) {
        return sysRoleMapper.selectById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(SysRole entity, Long operatorId) {
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        sysRoleMapper.insert(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(SysRole entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        sysRoleMapper.updateById(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        sysRoleMapper.deleteRoleMenuByRoleId(id);
        sysRoleMapper.deleteById(id);
    }

    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return sysRoleMapper.selectMenuIdsByRoleId(roleId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMenus(Long roleId, List<Long> menuIds, Long operatorId) {
        sysRoleMapper.deleteRoleMenuByRoleId(roleId);
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                sysRoleMapper.insertRoleMenu(roleId, menuId);
            }
        }
    }
}
