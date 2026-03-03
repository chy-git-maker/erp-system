package com.erp.mapper;

import com.erp.entity.BizPurchasePayment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizPurchasePaymentMapper {
    int insert(BizPurchasePayment entity);
    int updateById(BizPurchasePayment entity);
    BizPurchasePayment selectById(Long id);
    List<BizPurchasePayment> selectPage(@Param("paymentNo") String paymentNo, @Param("supplierId") Long supplierId, @Param("status") String status);
    /** 查询所有已确认的付款单（用于资金流水重建） */
    List<BizPurchasePayment> selectAllConfirmed();
    int deleteById(Long id);
}
