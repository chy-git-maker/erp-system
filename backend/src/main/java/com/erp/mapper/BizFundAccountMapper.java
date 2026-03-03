package com.erp.mapper;

import com.erp.entity.BizFundAccount;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BizFundAccountMapper {
    int insert(BizFundAccount entity);
    int updateById(BizFundAccount entity);
    int updateBalance(@Param("id") Long id, @Param("balance") BigDecimal balance);
    BizFundAccount selectById(Long id);
    /** 按账户编码查询（用于唯一性校验），未删除的 */
    BizFundAccount selectByAccountCode(@Param("accountCode") String accountCode);
    List<BizFundAccount> selectPage(@Param("accountType") String accountType, @Param("status") Integer status);
    List<BizFundAccount> selectAll();
    /** 未删除的资金账户数量，用于启动时判断是否需要初始化 */
    int selectCount();
    int deleteById(Long id);
}
