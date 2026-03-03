package com.erp.mapper;

import com.erp.entity.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysUserMapper {
    int insert(SysUser entity);
    int updateById(SysUser entity);
    SysUser selectById(Long id);
    SysUser selectByUsername(@Param("username") String username, @Param("deleted") Integer deleted);
    List<SysUser> selectPage(@Param("username") String username, @Param("realName") String realName,
                             @Param("deptId") Long deptId, @Param("status") Integer status);
    int deleteById(Long id);
}
