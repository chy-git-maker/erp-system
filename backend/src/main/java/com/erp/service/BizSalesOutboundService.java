package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.common.PageResult;
import com.erp.entity.BizSalesOrder;
import com.erp.entity.BizSalesOutbound;
import com.erp.entity.BizSalesOutboundDetail;
import com.erp.entity.BizSalesReceipt;
import com.erp.mapper.BizSalesOrderMapper;
import com.erp.mapper.BizSalesOutboundMapper;
import com.erp.mapper.BizSalesReceiptMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class BizSalesOutboundService {

    @Autowired
    private BizSalesOutboundMapper mapper;
    @Autowired
    private BizSalesOrderMapper bizSalesOrderMapper;
    @Autowired
    private BizSalesReceiptMapper bizSalesReceiptMapper;
    @Autowired
    private InventorySyncService inventorySyncService;

    public PageResult<BizSalesOutbound> page(int pageNum, int pageSize, String outboundNo, Long customerId, String status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizSalesOutbound> list = mapper.selectPage(outboundNo, customerId, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizSalesOutbound getById(Long id) {
        BizSalesOutbound o = mapper.selectById(id);
        if (o != null) o.setDetails(mapper.selectDetailsByOutboundId(id));
        return o;
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(BizSalesOutbound entity, Long operatorId) {
        if ("confirmed".equals(entity.getStatus()) && entity.getSalesOrderId() != null)
            checkOrderFullyPaidIfLinked(entity.getSalesOrderId());
        if (entity.getOutboundNo() == null || entity.getOutboundNo().isEmpty())
            entity.setOutboundNo("SOB" + System.currentTimeMillis());
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : "draft");
        entity.setTotalAmount(entity.getDetails() != null ? entity.getDetails().stream().map(BizSalesOutboundDetail::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO);
        mapper.insert(entity);
        if (entity.getDetails() != null) {
            for (BizSalesOutboundDetail d : entity.getDetails()) {
                d.setOutboundId(entity.getId());
                mapper.insertDetail(d);
            }
        }
        if ("confirmed".equals(entity.getStatus())) {
            BizSalesOutbound full = getById(entity.getId());
            if (full != null && full.getDetails() != null) {
                inventorySyncService.applySalesOutbound(full);
                createReceiptFromOutbound(full, operatorId);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(BizSalesOutbound entity, Long operatorId) {
        BizSalesOutbound old = getById(entity.getId());
        if (old != null && !"confirmed".equals(old.getStatus()) && "confirmed".equals(entity.getStatus()) && entity.getSalesOrderId() != null)
            checkOrderFullyPaidIfLinked(entity.getSalesOrderId());
        entity.setUpdateBy(operatorId);
        entity.setTotalAmount(entity.getDetails() != null ? entity.getDetails().stream().map(BizSalesOutboundDetail::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO);
        mapper.updateById(entity);
        mapper.deleteDetailsByOutboundId(entity.getId());
        if (entity.getDetails() != null) {
            for (BizSalesOutboundDetail d : entity.getDetails()) {
                d.setOutboundId(entity.getId());
                mapper.insertDetail(d);
            }
        }
        if (old != null && !"confirmed".equals(old.getStatus()) && "confirmed".equals(entity.getStatus())) {
            BizSalesOutbound full = getById(entity.getId());
            if (full != null && full.getDetails() != null) {
                inventorySyncService.applySalesOutbound(full);
                createReceiptFromOutbound(full, operatorId);
            }
        }
    }

    private void checkOrderFullyPaidIfLinked(Long salesOrderId) {
        if (salesOrderId == null) return;
        BizSalesOrder order = bizSalesOrderMapper.selectById(salesOrderId);
        if (order == null) return;
        BigDecimal total = order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal received = order.getReceivedAmount() != null ? order.getReceivedAmount() : BigDecimal.ZERO;
        if (received.compareTo(total) < 0) {
            throw new BusinessException("关联的销售订单未付清尾款，仅已付清订单可出库。订单号：" + order.getOrderNo());
        }
    }

    /** 销售出库确认时，将已确认出库的订单数据写入销售收款模块（生成草稿收款单，关联客户、金额、关联销售订单） */
    private void createReceiptFromOutbound(BizSalesOutbound outbound, Long operatorId) {
        if (outbound.getSalesOrderId() == null || outbound.getCustomerId() == null || outbound.getTotalAmount() == null) return;
        BizSalesReceipt receipt = new BizSalesReceipt();
        receipt.setReceiptNo("SR" + System.currentTimeMillis());
        receipt.setCustomerId(outbound.getCustomerId());
        receipt.setReceiptDate(outbound.getOutboundDate() != null ? outbound.getOutboundDate() : new Date());
        receipt.setAmount(outbound.getTotalAmount());
        receipt.setFundAccountId(1L);
        receipt.setSalesOrderIds(String.valueOf(outbound.getSalesOrderId()));
        receipt.setStatus("draft");
        receipt.setRemark("出库单 " + outbound.getOutboundNo() + " 确认自动生成");
        receipt.setCreateBy(operatorId);
        bizSalesReceiptMapper.insert(receipt);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        mapper.deleteDetailsByOutboundId(id);
        mapper.deleteById(id);
    }
}
