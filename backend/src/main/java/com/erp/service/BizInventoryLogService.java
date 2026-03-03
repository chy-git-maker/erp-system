package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizInventoryLog;
import com.erp.mapper.BizInventoryLogMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizInventoryLogService {

    @Autowired
    private BizInventoryLogMapper mapper;

    public PageResult<BizInventoryLog> page(int pageNum, int pageSize, Long warehouseId, Long productId, String bizType, String bizNo, String relatedOrderNo) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizInventoryLog> list = mapper.selectPage(warehouseId, productId, bizType, bizNo, relatedOrderNo);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }
}
