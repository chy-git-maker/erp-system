package com.erp.mapper;

import com.erp.entity.BizInventory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizInventoryMapper {
    List<BizInventory> selectPage(@Param("warehouseId") Long warehouseId, @Param("productId") Long productId);
    BizInventory selectByWarehouseAndProduct(@Param("warehouseId") Long warehouseId, @Param("productId") Long productId);
    int insert(BizInventory entity);
    int updateById(BizInventory entity);
}
