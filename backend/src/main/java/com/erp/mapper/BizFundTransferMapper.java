package com.erp.mapper;

import com.erp.entity.BizFundTransfer;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizFundTransferMapper {
    int insert(BizFundTransfer entity);
    int updateById(BizFundTransfer entity);
    BizFundTransfer selectById(Long id);
    List<BizFundTransfer> selectPage(@Param("transferNo") String transferNo, @Param("status") String status);
    /** 查询所有已确认的转账单（用于资金流水重建） */
    List<BizFundTransfer> selectAllConfirmed();
    int deleteById(Long id);
}
