package com.erp.service;

import com.erp.entity.SysMenu;
import com.erp.mapper.SysMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    public List<SysMenu> tree() {
        List<SysMenu> all = sysMenuMapper.selectAll();
        return buildTree(all, 0L);
    }

    private List<SysMenu> buildTree(List<SysMenu> all, Long parentId) {
        return all.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .peek(m -> m.setChildren(buildTree(all, m.getId())))
                .collect(Collectors.toList());
    }

    public SysMenu getById(Long id) {
        return sysMenuMapper.selectById(id);
    }

    public void save(SysMenu entity, Long operatorId) {
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        entity.setVisible(entity.getVisible() != null ? entity.getVisible() : 1);
        sysMenuMapper.insert(entity);
    }

    public void update(SysMenu entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        sysMenuMapper.updateById(entity);
    }

    public void deleteById(Long id) {
        sysMenuMapper.deleteById(id);
    }
}
