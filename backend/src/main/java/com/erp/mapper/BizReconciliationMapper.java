package com.erp.mapper;

import com.erp.entity.BizReconciliation;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizReconciliationMapper {
    int insert(BizReconciliation entity);
    int updateById(BizReconciliation entity);
    BizReconciliation selectById(Long id);
    List<BizReconciliation> selectPage(@Param("fundAccountId") Long fundAccountId, @Param("status") String status);
    int deleteById(Long id);
}
