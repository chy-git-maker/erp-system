package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizProduct;
import com.erp.mapper.BizProductMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizProductService {

    @Autowired
    private BizProductMapper bizProductMapper;

    public PageResult<BizProduct> page(int pageNum, int pageSize, String productCode, String productName, Long categoryId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizProduct> list = bizProductMapper.selectPage(productCode, productName, categoryId, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public List<BizProduct> listByCategory(Long categoryId) {
        return bizProductMapper.selectListByCategory(categoryId);
    }

    public BizProduct getById(Long id) {
        return bizProductMapper.selectById(id);
    }

    public void save(BizProduct entity, Long operatorId) {
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        entity.setUnit(entity.getUnit() != null ? entity.getUnit() : "个");
        bizProductMapper.insert(entity);
    }

    public void update(BizProduct entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        bizProductMapper.updateById(entity);
    }

    public void deleteById(Long id) {
        bizProductMapper.deleteById(id);
    }
}
