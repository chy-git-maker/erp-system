package com.erp.mapper;

import com.erp.entity.SysMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysMenuMapper {
    int insert(SysMenu entity);
    int updateById(SysMenu entity);
    SysMenu selectById(Long id);
    List<SysMenu> selectByParentId(Long parentId);
    List<SysMenu> selectAll();
    List<SysMenu> selectByRoleIds(@Param("roleIds") List<Long> roleIds);
    int deleteById(Long id);
}
