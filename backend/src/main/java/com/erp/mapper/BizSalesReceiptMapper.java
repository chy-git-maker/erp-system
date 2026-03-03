package com.erp.mapper;

import com.erp.entity.BizSalesReceipt;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizSalesReceiptMapper {
    int insert(BizSalesReceipt entity);
    int updateById(BizSalesReceipt entity);
    BizSalesReceipt selectById(Long id);
    List<BizSalesReceipt> selectPage(@Param("receiptNo") String receiptNo, @Param("customerId") Long customerId, @Param("status") String status);
    /** 查询所有已确认的收款单（用于资金流水重建） */
    List<BizSalesReceipt> selectAllConfirmed();
    int deleteById(Long id);
}
