package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizWarehouse;
import com.erp.mapper.BizWarehouseMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizWarehouseService {

    @Autowired
    private BizWarehouseMapper bizWarehouseMapper;

    public PageResult<BizWarehouse> page(int pageNum, int pageSize, String warehouseCode, String warehouseName, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizWarehouse> list = bizWarehouseMapper.selectPage(warehouseCode, warehouseName, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public List<BizWarehouse> listAll() {
        return bizWarehouseMapper.selectAll();
    }

    public BizWarehouse getById(Long id) {
        return bizWarehouseMapper.selectById(id);
    }

    public void save(BizWarehouse entity, Long operatorId) {
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        bizWarehouseMapper.insert(entity);
    }

    public void update(BizWarehouse entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        bizWarehouseMapper.updateById(entity);
    }

    public void deleteById(Long id) {
        bizWarehouseMapper.deleteById(id);
    }
}
