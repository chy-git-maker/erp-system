package com.erp.mapper;

import com.erp.entity.BizInventoryLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizInventoryLogMapper {
    int insert(BizInventoryLog entity);
    List<BizInventoryLog> selectPage(@Param("warehouseId") Long warehouseId, @Param("productId") Long productId, @Param("bizType") String bizType, @Param("bizNo") String bizNo, @Param("relatedOrderNo") String relatedOrderNo);
}
