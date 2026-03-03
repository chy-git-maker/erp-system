package com.erp.mapper;

import com.erp.entity.BizWarehouse;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizWarehouseMapper {
    int insert(BizWarehouse entity);
    int updateById(BizWarehouse entity);
    BizWarehouse selectById(Long id);
    List<BizWarehouse> selectPage(@Param("warehouseCode") String warehouseCode, @Param("warehouseName") String warehouseName, @Param("status") Integer status);
    List<BizWarehouse> selectAll();
    int deleteById(Long id);
}
