package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizCustomer;
import com.erp.mapper.BizCustomerMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizCustomerService {

    @Autowired
    private BizCustomerMapper bizCustomerMapper;

    public PageResult<BizCustomer> page(int pageNum, int pageSize, String customerCode, String customerName, Long salesmanId, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizCustomer> list = bizCustomerMapper.selectPage(customerCode, customerName, salesmanId, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizCustomer getById(Long id) {
        return bizCustomerMapper.selectById(id);
    }

    public void save(BizCustomer entity, Long operatorId) {
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        bizCustomerMapper.insert(entity);
    }

    public void update(BizCustomer entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        bizCustomerMapper.updateById(entity);
    }

    public void deleteById(Long id) {
        bizCustomerMapper.deleteById(id);
    }
}
