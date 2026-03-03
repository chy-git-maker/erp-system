package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizSupplier;
import com.erp.mapper.BizSupplierMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizSupplierService {

    @Autowired
    private BizSupplierMapper bizSupplierMapper;

    public PageResult<BizSupplier> page(int pageNum, int pageSize, String supplierCode, String supplierName, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizSupplier> list = bizSupplierMapper.selectPage(supplierCode, supplierName, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizSupplier getById(Long id) {
        return bizSupplierMapper.selectById(id);
    }

    public void save(BizSupplier entity, Long operatorId) {
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        bizSupplierMapper.insert(entity);
    }

    public void update(BizSupplier entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        bizSupplierMapper.updateById(entity);
    }

    public void deleteById(Long id) {
        bizSupplierMapper.deleteById(id);
    }
}
