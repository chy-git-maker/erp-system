package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.common.PageResult;
import com.erp.entity.BizSalesReceipt;
import com.erp.mapper.BizSalesReceiptMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class BizSalesReceiptService {

    @Autowired
    private BizSalesReceiptMapper mapper;
    @Autowired
    private FundSyncService fundSyncService;

    /** 校验关联销售单ID格式（销售收款与销售订单关联，有订单付款即需在收款模块记录，不要求出库已确认） */
    private void validateSalesOrderIdsFormat(String salesOrderIds) {
        if (!StringUtils.hasText(salesOrderIds)) return;
        for (String s : salesOrderIds.split(",")) {
            String idStr = s.trim();
            if (idStr.isEmpty()) continue;
            try {
                Long.parseLong(idStr);
            } catch (NumberFormatException e) {
                throw new BusinessException("关联销售单ID格式错误：" + idStr);
            }
        }
    }

    public PageResult<BizSalesReceipt> page(int pageNum, int pageSize, String receiptNo, Long customerId, String status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizSalesReceipt> list = mapper.selectPage(receiptNo, customerId, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizSalesReceipt getById(Long id) {
        return mapper.selectById(id);
    }

    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void save(BizSalesReceipt entity, Long operatorId) {
        validateSalesOrderIdsFormat(entity.getSalesOrderIds());
        if (entity.getReceiptNo() == null || entity.getReceiptNo().isEmpty())
            entity.setReceiptNo("SR" + System.currentTimeMillis());
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : "confirmed");
        mapper.insert(entity);
        if ("confirmed".equals(entity.getStatus())) {
            fundSyncService.applySalesReceipt(entity, operatorId);
        }
    }

    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public void update(BizSalesReceipt entity, Long operatorId) {
        validateSalesOrderIdsFormat(entity.getSalesOrderIds());
        BizSalesReceipt old = mapper.selectById(entity.getId());
        entity.setUpdateBy(operatorId);
        mapper.updateById(entity);
        if (old != null && !"confirmed".equals(old.getStatus()) && "confirmed".equals(entity.getStatus())) {
            fundSyncService.applySalesReceipt(entity, operatorId);
        }
    }

    public void deleteById(Long id) {
        mapper.deleteById(id);
    }
}
