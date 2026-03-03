package com.erp.service;

import com.erp.common.PageResult;
import com.erp.entity.BizTransferOrder;
import com.erp.entity.BizTransferOrderDetail;
import com.erp.mapper.BizTransferOrderMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BizTransferOrderService {

    @Autowired
    private BizTransferOrderMapper mapper;
    @Autowired
    private InventorySyncService inventorySyncService;

    public PageResult<BizTransferOrder> page(int pageNum, int pageSize, String transferNo, String status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizTransferOrder> list = mapper.selectPage(transferNo, status);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public BizTransferOrder getById(Long id) {
        BizTransferOrder o = mapper.selectById(id);
        if (o != null) o.setDetails(mapper.selectDetailsByTransferId(id));
        return o;
    }

    @Transactional(rollbackFor = Exception.class)
    public void save(BizTransferOrder entity, Long operatorId) {
        if (entity.getTransferNo() == null || entity.getTransferNo().isEmpty())
            entity.setTransferNo("TR" + System.currentTimeMillis());
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : "draft");
        mapper.insert(entity);
        if (entity.getDetails() != null) {
            for (BizTransferOrderDetail d : entity.getDetails()) {
                d.setTransferId(entity.getId());
                mapper.insertDetail(d);
            }
        }
        if ("confirmed".equals(entity.getStatus())) {
            BizTransferOrder full = getById(entity.getId());
            if (full != null && full.getDetails() != null) inventorySyncService.applyTransferOrder(full);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(BizTransferOrder entity, Long operatorId) {
        BizTransferOrder old = getById(entity.getId());
        entity.setUpdateBy(operatorId);
        mapper.updateById(entity);
        mapper.deleteDetailsByTransferId(entity.getId());
        if (entity.getDetails() != null) {
            for (BizTransferOrderDetail d : entity.getDetails()) {
                d.setTransferId(entity.getId());
                mapper.insertDetail(d);
            }
        }
        if (old != null && !"confirmed".equals(old.getStatus()) && "confirmed".equals(entity.getStatus())) {
            BizTransferOrder full = getById(entity.getId());
            if (full != null && full.getDetails() != null) inventorySyncService.applyTransferOrder(full);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        mapper.deleteDetailsByTransferId(id);
        mapper.deleteById(id);
    }
}
