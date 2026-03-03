package com.erp.mapper;

import com.erp.entity.BizCustomer;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizCustomerMapper {
    int insert(BizCustomer entity);
    int updateById(BizCustomer entity);
    BizCustomer selectById(Long id);
    List<BizCustomer> selectPage(@Param("customerCode") String customerCode, @Param("customerName") String customerName, @Param("salesmanId") Long salesmanId, @Param("status") Integer status);
    int deleteById(Long id);
}
