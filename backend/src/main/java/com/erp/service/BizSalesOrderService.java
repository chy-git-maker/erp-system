package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizSalesOrder;
import com.erp.entity.BizSalesOrderDetail;
import com.erp.mapper.BizSalesOrderMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BizSalesOrderService {

    @Autowired
    private BizSalesOrderMapper bizSalesOrderMapper;

    public PageResult<BizSalesOrder> page(int pageNum, int pageSize, String orderNo, Long customerId, String status, Boolean paidOnly, Boolean outboundConfirmedOnly) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizSalesOrder> list = bizSalesOrderMapper.selectPage(orderNo, customerId, status, paidOnly, outboundConfirmedOnly);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizSalesOrder getById(Long id) {
        BizSalesOrder o = bizSalesOrderMapper.selectById(id);
        if (o != null) {
            o.setDetails(bizSalesOrderMapper.selectDetailsByOrderId(id));
        }
        return o;
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(BizSalesOrder entity, Long operatorId) {
        if (entity.getOrderNo() == null || entity.getOrderNo().isEmpty()) {
            entity.setOrderNo("SO" + System.currentTimeMillis());
        }
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : "draft");
        entity.setTotalAmount(entity.getDetails() != null ? entity.getDetails().stream().map(BizSalesOrderDetail::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO);
        entity.setReceivedAmount(BigDecimal.ZERO);
        bizSalesOrderMapper.insert(entity);
        if (entity.getDetails() != null) {
            for (BizSalesOrderDetail d : entity.getDetails()) {
                d.setOrderId(entity.getId());
                d.setOutboundQuantity(BigDecimal.ZERO);
                bizSalesOrderMapper.insertDetail(d);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(BizSalesOrder entity, Long operatorId) {
        entity.setUpdateBy(operatorId);
        entity.setTotalAmount(entity.getDetails() != null ? entity.getDetails().stream().map(BizSalesOrderDetail::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO);
        bizSalesOrderMapper.updateById(entity);
        bizSalesOrderMapper.deleteDetailsByOrderId(entity.getId());
        if (entity.getDetails() != null) {
            for (BizSalesOrderDetail d : entity.getDetails()) {
                d.setOrderId(entity.getId());
                d.setOutboundQuantity(d.getOutboundQuantity() != null ? d.getOutboundQuantity() : BigDecimal.ZERO);
                bizSalesOrderMapper.insertDetail(d);
            }
        }
    }

    /** 仅修改订单状态（草稿/已确认） */
    public void updateStatus(Long id, String status, Long operatorId) {
        if (id == null || status == null || status.isEmpty()) return;
        bizSalesOrderMapper.updateStatus(id, status, operatorId);
    }

    public void deleteById(Long id) {
        bizSalesOrderMapper.deleteDetailsByOrderId(id);
        bizSalesOrderMapper.deleteById(id);
    }
}
