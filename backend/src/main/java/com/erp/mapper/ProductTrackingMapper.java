package com.erp.mapper;

import com.erp.entity.ProductTrackingRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品订单追踪：从采购入库、销售出库及关联订单汇总
 */
public interface ProductTrackingMapper {
    List<ProductTrackingRecord> selectPage(
            @Param("productId") Long productId,
            @Param("purchaseOrderNo") String purchaseOrderNo,
            @Param("salesOrderNo") String salesOrderNo,
            @Param("orderType") String orderType);
}
