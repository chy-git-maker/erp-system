package com.erp.mapper;

import com.erp.entity.BizPurchaseOrder;
import com.erp.entity.BizPurchaseOrderDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizPurchaseOrderMapper {
    int insert(BizPurchaseOrder entity);
    int updateById(BizPurchaseOrder entity);
    BizPurchaseOrder selectById(Long id);
    List<BizPurchaseOrder> selectPage(@Param("orderNo") String orderNo, @Param("supplierId") Long supplierId, @Param("status") String status);
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updateBy") Long updateBy);
    int addPaidAmount(@Param("orderId") Long orderId, @Param("amount") java.math.BigDecimal amount);
    int deleteById(Long id);
    int insertDetail(BizPurchaseOrderDetail d);
    int updateDetail(BizPurchaseOrderDetail d);
    List<BizPurchaseOrderDetail> selectDetailsByOrderId(Long orderId);
    int deleteDetailsByOrderId(Long orderId);
}
