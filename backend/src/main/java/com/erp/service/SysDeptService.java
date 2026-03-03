package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.entity.SysDept;
import com.erp.mapper.SysDeptMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysDeptService {

    @Autowired
    private SysDeptMapper sysDeptMapper;

    public List<SysDept> tree() {
        List<SysDept> all = sysDeptMapper.selectAll();
        return buildTree(all, 0L);
    }

    private List<SysDept> buildTree(List<SysDept> all, Long parentId) {
        return all.stream()
                .filter(d -> parentId.equals(d.getParentId()))
                .peek(d -> d.setChildren(buildTree(all, d.getId())))
                .collect(Collectors.toList());
    }

    public SysDept getById(Long id) {
        return sysDeptMapper.selectById(id);
    }

    public void save(SysDept entity, Long operatorId) {
        checkDuplicateName(entity.getParentId(), entity.getDeptName(), null);
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        sysDeptMapper.insert(entity);
    }

    public void update(SysDept entity, Long operatorId) {
        checkDuplicateName(entity.getParentId(), entity.getDeptName(), entity.getId());
        entity.setUpdateBy(operatorId);
        sysDeptMapper.updateById(entity);
    }

    private void checkDuplicateName(Long parentId, String deptName, Long excludeId) {
        if (deptName == null || deptName.trim().isEmpty()) return;
        Long pid = parentId != null ? parentId : 0L;
        if (sysDeptMapper.selectByParentIdAndName(pid, deptName.trim(), excludeId) != null) {
            throw new BusinessException("同一上级下已存在同名部门「" + deptName + "」，请使用其他名称");
        }
    }

    public void deleteById(Long id) {
        sysDeptMapper.deleteById(id);
    }
}
