package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizFundTransfer;
import com.erp.mapper.BizFundTransferMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizFundTransferService {

    @Autowired
    private BizFundTransferMapper mapper;
    @Autowired
    private FundSyncService fundSyncService;

    public PageResult<BizFundTransfer> page(int pageNum, int pageSize, String transferNo, String status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizFundTransfer> list = mapper.selectPage(transferNo, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizFundTransfer getById(Long id) {
        return mapper.selectById(id);
    }

    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void save(BizFundTransfer entity, Long operatorId) {
        if (entity.getTransferNo() == null || entity.getTransferNo().isEmpty())
            entity.setTransferNo("FT" + System.currentTimeMillis());
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : "confirmed");
        mapper.insert(entity);
        if ("confirmed".equals(entity.getStatus())) {
            fundSyncService.applyFundTransfer(entity, operatorId);
        }
    }

    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void update(BizFundTransfer entity, Long operatorId) {
        BizFundTransfer old = mapper.selectById(entity.getId());
        entity.setUpdateBy(operatorId);
        mapper.updateById(entity);
        if (old != null && !"confirmed".equals(old.getStatus()) && "confirmed".equals(entity.getStatus())) {
            fundSyncService.applyFundTransfer(entity, operatorId);
        }
    }

    public void deleteById(Long id) {
        mapper.deleteById(id);
    }
}
