package com.erp.mapper;

import com.erp.entity.BizSalesOrder;
import com.erp.entity.BizSalesOrderDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizSalesOrderMapper {
    int insert(BizSalesOrder entity);
    int updateById(BizSalesOrder entity);
    BizSalesOrder selectById(Long id);
    List<BizSalesOrder> selectPage(@Param("orderNo") String orderNo, @Param("customerId") Long customerId, @Param("status") String status, @Param("paidOnly") Boolean paidOnly, @Param("outboundConfirmedOnly") Boolean outboundConfirmedOnly);
    int addReceivedAmount(@Param("orderId") Long orderId, @Param("amount") java.math.BigDecimal amount);
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updateBy") Long updateBy);
    int deleteById(Long id);
    int insertDetail(BizSalesOrderDetail d);
    List<BizSalesOrderDetail> selectDetailsByOrderId(Long orderId);
    int deleteDetailsByOrderId(Long orderId);
}
