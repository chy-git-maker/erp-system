package com.erp.mapper;

import com.erp.entity.BizProductCategory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizProductCategoryMapper {
    int insert(BizProductCategory entity);
    int updateById(BizProductCategory entity);
    BizProductCategory selectById(Long id);
    List<BizProductCategory> selectByParentId(Long parentId);
    List<BizProductCategory> selectAll(@Param("categoryName") String categoryName, @Param("status") Integer status);
    /** 同父级下是否存在同名分类（excludeId 用于编辑时排除自身） */
    int countByParentIdAndName(@Param("parentId") Long parentId, @Param("categoryName") String categoryName, @Param("excludeId") Long excludeId);
    /** 统计某分类下的直接子分类数量 */
    int countByParentId(@Param("parentId") Long parentId);
    int deleteById(Long id);
}
