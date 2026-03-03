package com.erp.mapper;

import com.erp.entity.SysOperationLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysOperationLogMapper {
    int insert(SysOperationLog entity);
    List<SysOperationLog> selectPage(@Param("username") String username, @Param("module") String module);
}
