package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.common.PageResult;
import com.erp.entity.BizPurchaseOrder;
import com.erp.entity.BizPurchaseOrderDetail;
import com.erp.mapper.BizPurchaseOrderMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BizPurchaseOrderService {

    @Autowired
    private BizPurchaseOrderMapper bizPurchaseOrderMapper;

    public PageResult<BizPurchaseOrder> page(int pageNum, int pageSize, String orderNo, Long supplierId, String status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizPurchaseOrder> list = bizPurchaseOrderMapper.selectPage(orderNo, supplierId, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizPurchaseOrder getById(Long id) {
        BizPurchaseOrder o = bizPurchaseOrderMapper.selectById(id);
        if (o != null) {
            o.setDetails(bizPurchaseOrderMapper.selectDetailsByOrderId(id));
        }
        return o;
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(BizPurchaseOrder entity, Long operatorId) {
        if (entity.getOrderNo() == null || entity.getOrderNo().isEmpty()) {
            entity.setOrderNo("PO" + System.currentTimeMillis());
        }
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : "draft");
        entity.setTotalAmount(entity.getDetails() != null ? entity.getDetails().stream().map(BizPurchaseOrderDetail::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO);
        entity.setPaidAmount(BigDecimal.ZERO);
        bizPurchaseOrderMapper.insert(entity);
        if (entity.getDetails() != null) {
            for (BizPurchaseOrderDetail d : entity.getDetails()) {
                d.setOrderId(entity.getId());
                d.setInboundQuantity(BigDecimal.ZERO);
                bizPurchaseOrderMapper.insertDetail(d);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(BizPurchaseOrder entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        // 总金额仅由明细重算，编辑不可直接改；已付、状态由 Mapper 的 updateById 排除，不随编辑更新
        entity.setTotalAmount(entity.getDetails() != null ? entity.getDetails().stream().map(BizPurchaseOrderDetail::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO);
        bizPurchaseOrderMapper.updateById(entity);
        bizPurchaseOrderMapper.deleteDetailsByOrderId(entity.getId());
        if (entity.getDetails() != null) {
            for (BizPurchaseOrderDetail d : entity.getDetails()) {
                d.setOrderId(entity.getId());
                d.setInboundQuantity(d.getInboundQuantity() != null ? d.getInboundQuantity() : BigDecimal.ZERO);
                bizPurchaseOrderMapper.insertDetail(d);
            }
        }
    }

    /** 仅修改订单状态（草稿/已确认） */
    public void updateStatus(Long id, String status, Long operatorId) {
        if (id == null || status == null || status.isEmpty()) return;
        bizPurchaseOrderMapper.updateStatus(id, status, operatorId);
    }

    public void deleteById(Long id) {
        bizPurchaseOrderMapper.deleteDetailsByOrderId(id);
        bizPurchaseOrderMapper.deleteById(id);
    }
}
