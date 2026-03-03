package com.erp.mapper;

import com.erp.entity.BizTransferOrder;
import com.erp.entity.BizTransferOrderDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizTransferOrderMapper {
    int insert(BizTransferOrder entity);
    int updateById(BizTransferOrder entity);
    BizTransferOrder selectById(Long id);
    List<BizTransferOrder> selectPage(@Param("transferNo") String transferNo, @Param("status") String status);
    int deleteById(Long id);
    int insertDetail(BizTransferOrderDetail d);
    List<BizTransferOrderDetail> selectDetailsByTransferId(Long transferId);
    int deleteDetailsByTransferId(Long transferId);
}
