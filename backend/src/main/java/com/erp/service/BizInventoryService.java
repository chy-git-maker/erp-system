package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizInventory;
import com.erp.mapper.BizInventoryMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizInventoryService {

    @Autowired
    private BizInventoryMapper bizInventoryMapper;

    public PageResult<BizInventory> page(int pageNum, int pageSize, Long warehouseId, Long productId) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizInventory> list = bizInventoryMapper.selectPage(warehouseId, productId);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }
}
