package com.erp.mapper;

import com.erp.entity.SysRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysRoleMapper {
    int insert(SysRole entity);
    int updateById(SysRole entity);
    SysRole selectById(Long id);
    List<SysRole> selectPage(@Param("roleCode") String roleCode, @Param("roleName") String roleName, @Param("status") Integer status);
    List<SysRole> selectByUserId(Long userId);
    int deleteById(Long id);
    int deleteUserRoleByUserId(Long userId);
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
    List<Long> selectMenuIdsByRoleId(Long roleId);
    int deleteRoleMenuByRoleId(Long roleId);
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
}
