package com.erp.mapper;

import com.erp.entity.BizProduct;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizProductMapper {
    int insert(BizProduct entity);
    int updateById(BizProduct entity);
    BizProduct selectById(Long id);
    List<BizProduct> selectPage(@Param("productCode") String productCode, @Param("productName") String productName, @Param("categoryId") Long categoryId, @Param("status") Integer status);
    List<BizProduct> selectListByCategory(Long categoryId);
    /** 统计使用该分类的商品数量 */
    int countByCategoryId(@Param("categoryId") Long categoryId);
    int deleteById(Long id);
}
