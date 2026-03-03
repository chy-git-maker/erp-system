package com.erp.mapper;

import com.erp.entity.BizFundFlow;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BizFundFlowMapper {
    int insert(BizFundFlow entity);
    List<BizFundFlow> selectPage(@Param("fundAccountId") Long fundAccountId, @Param("flowType") String flowType, @Param("relatedOrderNo") String relatedOrderNo);
    /** 清空资金流水表（用于从采购付款、销售收款、转账重新回填） */
    int deleteAll();
    /** 按账户汇总：收入减支出 = SUM(amount)，与资金流水模块一致，用于资金账户余额展示 */
    BigDecimal sumAmountByAccountId(@Param("fundAccountId") Long fundAccountId);
}
