package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizReconciliation;
import com.erp.mapper.BizReconciliationMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizReconciliationService {

    @Autowired
    private BizReconciliationMapper mapper;

    public PageResult<BizReconciliation> page(int pageNum, int pageSize, Long fundAccountId, String status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizReconciliation> list = mapper.selectPage(fundAccountId, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizReconciliation getById(Long id) {
        return mapper.selectById(id);
    }

    public void save(BizReconciliation entity, Long operatorId) {
        if (entity.getReconciliationNo() == null || entity.getReconciliationNo().isEmpty())
            entity.setReconciliationNo("RC" + System.currentTimeMillis());
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : "pending");
        mapper.insert(entity);
    }

    public void update(BizReconciliation entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        mapper.updateById(entity);
    }

    public void deleteById(Long id) {
        mapper.deleteById(id);
    }
}
