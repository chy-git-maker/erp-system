package com.erp.mapper;

import com.erp.entity.BizPurchaseInbound;
import com.erp.entity.BizPurchaseInboundDetail;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BizPurchaseInboundMapper {
    int insert(BizPurchaseInbound entity);
    int updateById(BizPurchaseInbound entity);
    BizPurchaseInbound selectById(Long id);
    List<BizPurchaseInbound> selectPage(@Param("inboundNo") String inboundNo, @Param("supplierId") Long supplierId, @Param("status") String status);
    int deleteById(Long id);
    int insertDetail(BizPurchaseInboundDetail d);
    List<BizPurchaseInboundDetail> selectDetailsByInboundId(Long inboundId);
    int deleteDetailsByInboundId(Long inboundId);

    /** 按采购订单汇总已确认入库总金额（采购付款可付金额以入库金额为准） */
    BigDecimal sumTotalAmountByPurchaseOrderId(@Param("purchaseOrderId") Long purchaseOrderId);
}
