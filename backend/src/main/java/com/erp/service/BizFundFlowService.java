package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizFundFlow;
import com.erp.mapper.BizFundFlowMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizFundFlowService {

    @Autowired
    private BizFundFlowMapper mapper;

    public PageResult<BizFundFlow> page(int pageNum, int pageSize, Long fundAccountId, String flowType, String relatedOrderNo) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizFundFlow> list = mapper.selectPage(fundAccountId, flowType, relatedOrderNo);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }
}
