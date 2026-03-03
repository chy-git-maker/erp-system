package com.erp.mapper;

import com.erp.entity.SysDictData;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysDictDataMapper {
    int insert(SysDictData entity);
    int updateById(SysDictData entity);
    SysDictData selectById(Long id);
    List<SysDictData> selectByDictType(String dictType);
    List<SysDictData> selectAll(@Param("dictType") String dictType, @Param("status") Integer status);
    int deleteById(Long id);
}
