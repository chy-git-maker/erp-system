package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizPurchaseInbound;
import com.erp.entity.BizPurchaseInboundDetail;
import com.erp.mapper.BizPurchaseInboundMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BizPurchaseInboundService {

    @Autowired
    private BizPurchaseInboundMapper mapper;
    @Autowired
    private InventorySyncService inventorySyncService;

    public PageResult<BizPurchaseInbound> page(int pageNum, int pageSize, String inboundNo, Long supplierId, String status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizPurchaseInbound> list = mapper.selectPage(inboundNo, supplierId, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizPurchaseInbound getById(Long id) {
        BizPurchaseInbound o = mapper.selectById(id);
        if (o != null) o.setDetails(mapper.selectDetailsByInboundId(id));
        return o;
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(BizPurchaseInbound entity, Long operatorId) {
        if (entity.getInboundNo() == null || entity.getInboundNo().isEmpty())
            entity.setInboundNo("PI" + System.currentTimeMillis());
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : "draft");
        entity.setTotalAmount(entity.getDetails() != null ? entity.getDetails().stream().map(BizPurchaseInboundDetail::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO);
        mapper.insert(entity);
        if (entity.getDetails() != null) {
            for (BizPurchaseInboundDetail d : entity.getDetails()) {
                d.setInboundId(entity.getId());
                mapper.insertDetail(d);
            }
        }
        if ("confirmed".equals(entity.getStatus())) {
            BizPurchaseInbound full = getById(entity.getId());
            if (full != null && full.getDetails() != null) {
                inventorySyncService.applyPurchaseInbound(full);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(BizPurchaseInbound entity, Long operatorId) {
        BizPurchaseInbound old = getById(entity.getId());
        entity.setUpdateBy(operatorId);
        entity.setTotalAmount(entity.getDetails() != null ? entity.getDetails().stream().map(BizPurchaseInboundDetail::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO);
        mapper.updateById(entity);
        mapper.deleteDetailsByInboundId(entity.getId());
        if (entity.getDetails() != null) {
            for (BizPurchaseInboundDetail d : entity.getDetails()) {
                d.setInboundId(entity.getId());
                mapper.insertDetail(d);
            }
        }
        if (old != null && !"confirmed".equals(old.getStatus()) && "confirmed".equals(entity.getStatus())) {
            BizPurchaseInbound full = getById(entity.getId());
            if (full != null && full.getDetails() != null) {
                inventorySyncService.applyPurchaseInbound(full);
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        mapper.deleteDetailsByInboundId(id);
        mapper.deleteById(id);
    }
}
