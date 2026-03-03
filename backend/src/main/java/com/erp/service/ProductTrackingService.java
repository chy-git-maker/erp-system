package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.ProductTrackingRecord;
import com.erp.mapper.ProductTrackingMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductTrackingService {

    @Autowired
    private ProductTrackingMapper mapper;

    public PageResult<ProductTrackingRecord> page(int pageNum, int pageSize, Long productId,
                                                   String purchaseOrderNo, String salesOrderNo, String orderType) {
        PageHelper.startPage(pageNum, pageSize);
        List<ProductTrackingRecord> list = mapper.selectPage(productId, purchaseOrderNo, salesOrderNo, orderType);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }
}
