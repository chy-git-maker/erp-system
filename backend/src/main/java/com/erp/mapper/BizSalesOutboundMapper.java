package com.erp.mapper;

import com.erp.entity.BizSalesOutbound;
import com.erp.entity.BizSalesOutboundDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizSalesOutboundMapper {
    int insert(BizSalesOutbound entity);
    int updateById(BizSalesOutbound entity);
    BizSalesOutbound selectById(Long id);
    List<BizSalesOutbound> selectPage(@Param("outboundNo") String outboundNo, @Param("customerId") Long customerId, @Param("status") String status);
    int countConfirmedBySalesOrderId(@Param("salesOrderId") Long salesOrderId);
    int deleteById(Long id);
    int insertDetail(BizSalesOutboundDetail d);
    List<BizSalesOutboundDetail> selectDetailsByOutboundId(Long outboundId);
    int deleteDetailsByOutboundId(Long outboundId);
}
