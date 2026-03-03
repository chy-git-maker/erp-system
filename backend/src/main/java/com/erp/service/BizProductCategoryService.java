package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.entity.BizProductCategory;
import com.erp.mapper.BizProductCategoryMapper;
import com.erp.mapper.BizProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BizProductCategoryService {

    @Autowired
    private BizProductCategoryMapper bizProductCategoryMapper;
    @Autowired
    private BizProductMapper bizProductMapper;

    public List<BizProductCategory> tree() {
        List<BizProductCategory> all = bizProductCategoryMapper.selectAll(null, 1);
        return buildTree(all, 0L);
    }

    private List<BizProductCategory> buildTree(List<BizProductCategory> all, Long parentId) {
        return all.stream()
                .filter(c -> parentId.equals(c.getParentId()))
                .peek(c -> c.setChildren(buildTree(all, c.getId())))
                .collect(Collectors.toList());
    }

    public List<BizProductCategory> listAll() {
        return bizProductCategoryMapper.selectAll(null, 1);
    }

    public void save(BizProductCategory entity) {
        if (entity.getCategoryName() != null) entity.setCategoryName(entity.getCategoryName().trim());
        if (entity.getCategoryName() == null || entity.getCategoryName().isEmpty())
            throw new BusinessException("分类名称不能为空");
        Long parentId = entity.getParentId() != null ? entity.getParentId() : 0L;
        if (bizProductCategoryMapper.countByParentIdAndName(parentId, entity.getCategoryName(), null) > 0)
            throw new BusinessException("同级下已存在同名分类，请勿重复");
        entity.setParentId(parentId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        bizProductCategoryMapper.insert(entity);
    }

    public void update(BizProductCategory entity) {
        if (entity.getCategoryName() != null) entity.setCategoryName(entity.getCategoryName().trim());
        if (entity.getCategoryName() == null || entity.getCategoryName().isEmpty())
            throw new BusinessException("分类名称不能为空");
        Long parentId = entity.getParentId() != null ? entity.getParentId() : 0L;
        if (bizProductCategoryMapper.countByParentIdAndName(parentId, entity.getCategoryName(), entity.getId()) > 0)
            throw new BusinessException("同级下已存在同名分类，请勿重复");
        bizProductCategoryMapper.updateById(entity);
    }

    public void deleteById(Long id) {
        if (bizProductCategoryMapper.countByParentId(id) > 0)
            throw new BusinessException("该分类下存在子分类，请先删除或移走子分类后再删");
        if (bizProductMapper.countByCategoryId(id) > 0)
            throw new BusinessException("该分类已被商品使用，无法删除");
        bizProductCategoryMapper.deleteById(id);
    }
}
