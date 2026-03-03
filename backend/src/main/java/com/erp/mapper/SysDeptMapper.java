package com.erp.mapper;

import com.erp.entity.SysDept;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysDeptMapper {
    int insert(SysDept entity);
    int updateById(SysDept entity);
    SysDept selectById(Long id);
    List<SysDept> selectByParentId(Long parentId);
    SysDept selectByParentIdAndName(@Param("parentId") Long parentId, @Param("deptName") String deptName, @Param("excludeId") Long excludeId);
    List<SysDept> selectAll();
    List<Long> selectDeptIdsByRoleId(Long roleId);
    int deleteById(Long id);
    int deleteRoleDeptByRoleId(Long roleId);
    int insertRoleDept(@Param("roleId") Long roleId, @Param("deptId") Long deptId);
}
