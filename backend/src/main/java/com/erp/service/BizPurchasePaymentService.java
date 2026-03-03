package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizPurchasePayment;
import com.erp.mapper.BizPurchasePaymentMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BizPurchasePaymentService {

    @Autowired
    private BizPurchasePaymentMapper mapper;
    @Autowired
    private FundSyncService fundSyncService;

    public PageResult<BizPurchasePayment> page(int pageNum, int pageSize, String paymentNo, Long supplierId, String status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizPurchasePayment> list = mapper.selectPage(paymentNo, supplierId, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizPurchasePayment getById(Long id) {
        return mapper.selectById(id);
    }

    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void save(BizPurchasePayment entity, Long operatorId) {
        if (entity.getPaymentNo() == null || entity.getPaymentNo().isEmpty())
            entity.setPaymentNo("PP" + System.currentTimeMillis());
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : "confirmed");
        mapper.insert(entity);
        if ("confirmed".equals(entity.getStatus())) {
            fundSyncService.applyPurchasePayment(entity, operatorId);
        }
    }

    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void update(BizPurchasePayment entity, Long operatorId) {
        BizPurchasePayment old = mapper.selectById(entity.getId());
        entity.setUpdateBy(operatorId);
        mapper.updateById(entity);
        if (old != null && !"confirmed".equals(old.getStatus()) && "confirmed".equals(entity.getStatus())) {
            fundSyncService.applyPurchasePayment(entity, operatorId);
        }
    }

    public void deleteById(Long id) {
        mapper.deleteById(id);
    }
}
