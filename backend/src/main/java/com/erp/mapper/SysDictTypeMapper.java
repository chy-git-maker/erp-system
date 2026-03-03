package com.erp.mapper;

import com.erp.entity.SysDictType;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysDictTypeMapper {
    int insert(SysDictType entity);
    int updateById(SysDictType entity);
    SysDictType selectById(Long id);
    List<SysDictType> selectAll(@Param("dictType") String dictType, @Param("dictName") String dictName, @Param("status") Integer status);
    int deleteById(Long id);
}
