package com.erp.mapper;

import com.erp.entity.SysConfig;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysConfigMapper {
    int insert(SysConfig entity);
    int updateById(SysConfig entity);
    SysConfig selectById(Long id);
    SysConfig selectByKey(String configKey);
    List<SysConfig> selectAll(@Param("configKey") String configKey);
    int deleteById(Long id);
}
