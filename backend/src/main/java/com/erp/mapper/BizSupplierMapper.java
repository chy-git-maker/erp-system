package com.erp.mapper;

import com.erp.entity.BizSupplier;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizSupplierMapper {
    int insert(BizSupplier entity);
    int updateById(BizSupplier entity);
    BizSupplier selectById(Long id);
    List<BizSupplier> selectPage(@Param("supplierCode") String supplierCode, @Param("supplierName") String supplierName, @Param("status") Integer status);
    int deleteById(Long id);
}
