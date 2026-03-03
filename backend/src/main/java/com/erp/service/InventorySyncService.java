package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.entity.*;
import com.erp.mapper.BizInventoryLogMapper;
import com.erp.mapper.BizInventoryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;

/**
 * 库存与业务同步：采购入库、销售出库、调拨确认时更新库存并写入库存流水。
 */
@Service
public class InventorySyncService {

    @Autowired
    private BizInventoryMapper inventoryMapper;
    @Autowired
    private BizInventoryLogMapper inventoryLogMapper;

    /** 采购入库确认：按明细增加仓库库存，写入入库流水 */
    @Transactional(rollbackFor = Exception.class)
    public void applyPurchaseInbound(BizPurchaseInbound inbound) {
        if (inbound == null || inbound.getWarehouseId() == null || inbound.getDetails() == null) return;
        java.util.Date bizDate = inbound.getInboundDate() != null ? inbound.getInboundDate() : new Date();
        for (BizPurchaseInboundDetail d : inbound.getDetails()) {
            if (d.getProductId() == null || d.getQuantity() == null || d.getQuantity().compareTo(BigDecimal.ZERO) <= 0) continue;
            BigDecimal price = d.getPrice() != null ? d.getPrice() : BigDecimal.ZERO;
            BigDecimal amount = d.getAmount() != null ? d.getAmount() : price.multiply(d.getQuantity());
            BizInventory inv = inventoryMapper.selectByWarehouseAndProduct(inbound.getWarehouseId(), d.getProductId());
            BigDecimal oldQty = BigDecimal.ZERO;
            BigDecimal oldAmount = BigDecimal.ZERO;
            if (inv != null) {
                oldQty = inv.getQuantity() != null ? inv.getQuantity() : BigDecimal.ZERO;
                oldAmount = inv.getAmount() != null ? inv.getAmount() : BigDecimal.ZERO;
            }
            BigDecimal newQty = oldQty.add(d.getQuantity());
            BigDecimal newAmount = oldAmount.add(amount);
            BigDecimal newCostPrice = newQty.compareTo(BigDecimal.ZERO) == 0 ? price : newAmount.divide(newQty, 4, RoundingMode.HALF_UP);
            if (inv == null) {
                inv = new BizInventory();
                inv.setWarehouseId(inbound.getWarehouseId());
                inv.setProductId(d.getProductId());
                inv.setQuantity(newQty);
                inv.setCostPrice(newCostPrice);
                inv.setAmount(newAmount);
                inv.setLockQuantity(BigDecimal.ZERO);
                inventoryMapper.insert(inv);
            } else {
                inv.setQuantity(newQty);
                inv.setCostPrice(newCostPrice);
                inv.setAmount(newAmount);
                inventoryMapper.updateById(inv);
            }
            BizInventoryLog log = new BizInventoryLog();
            log.setWarehouseId(inbound.getWarehouseId());
            log.setProductId(d.getProductId());
            log.setBizType("purchase_inbound");
            log.setBizNo(inbound.getInboundNo());
            log.setBizDetailId(d.getId());
            log.setQuantityChange(d.getQuantity());
            log.setQuantityAfter(newQty);
            log.setCostPrice(price);
            log.setAmountChange(amount);
            log.setAmountAfter(newAmount);
            log.setBizDate(bizDate);
            inventoryLogMapper.insert(log);
        }
    }

    /** 销售出库确认：按明细扣减仓库库存，写入出库流水 */
    @Transactional(rollbackFor = Exception.class)
    public void applySalesOutbound(BizSalesOutbound outbound) {
        if (outbound == null || outbound.getWarehouseId() == null || outbound.getDetails() == null) return;
        Date bizDate = outbound.getOutboundDate() != null ? outbound.getOutboundDate() : new Date();
        for (BizSalesOutboundDetail d : outbound.getDetails()) {
            if (d.getProductId() == null || d.getQuantity() == null || d.getQuantity().compareTo(BigDecimal.ZERO) <= 0) continue;
            BizInventory inv = inventoryMapper.selectByWarehouseAndProduct(outbound.getWarehouseId(), d.getProductId());
            if (inv == null) throw new BusinessException("库存不足：商品ID " + d.getProductId() + " 在仓库无库存");
            BigDecimal oldQty = inv.getQuantity() != null ? inv.getQuantity() : BigDecimal.ZERO;
            BigDecimal oldAmount = inv.getAmount() != null ? inv.getAmount() : BigDecimal.ZERO;
            if (oldQty.compareTo(d.getQuantity()) < 0) throw new BusinessException("库存不足：商品ID " + d.getProductId() + " 当前库存 " + oldQty + "，出库数量 " + d.getQuantity());
            BigDecimal costPrice = inv.getCostPrice() != null ? inv.getCostPrice() : BigDecimal.ZERO;
            BigDecimal newQty = oldQty.subtract(d.getQuantity());
            BigDecimal amountChange = costPrice.multiply(d.getQuantity()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal newAmount = oldAmount.subtract(amountChange);
            inv.setQuantity(newQty);
            inv.setAmount(newAmount);
            if (newQty.compareTo(BigDecimal.ZERO) == 0) inv.setCostPrice(null);
            inventoryMapper.updateById(inv);
            BizInventoryLog log = new BizInventoryLog();
            log.setWarehouseId(outbound.getWarehouseId());
            log.setProductId(d.getProductId());
            log.setBizType("sales_outbound");
            log.setBizNo(outbound.getOutboundNo());
            log.setBizDetailId(d.getId());
            log.setQuantityChange(d.getQuantity().negate());
            log.setQuantityAfter(newQty);
            log.setCostPrice(costPrice);
            log.setAmountChange(amountChange.negate());
            log.setAmountAfter(newAmount);
            log.setBizDate(bizDate);
            inventoryLogMapper.insert(log);
        }
    }

    /** 调拨确认：转出仓扣减、转入仓增加，各写流水 */
    @Transactional(rollbackFor = Exception.class)
    public void applyTransferOrder(BizTransferOrder order) {
        if (order == null || order.getOutWarehouseId() == null || order.getInWarehouseId() == null || order.getDetails() == null) return;
        Date bizDate = order.getTransferDate() != null ? order.getTransferDate() : new Date();
        for (BizTransferOrderDetail d : order.getDetails()) {
            if (d.getProductId() == null || d.getQuantity() == null || d.getQuantity().compareTo(BigDecimal.ZERO) <= 0) continue;
            BizInventory outInv = inventoryMapper.selectByWarehouseAndProduct(order.getOutWarehouseId(), d.getProductId());
            if (outInv == null) throw new BusinessException("调出仓库存不足：商品ID " + d.getProductId());
            BigDecimal outQty = outInv.getQuantity() != null ? outInv.getQuantity() : BigDecimal.ZERO;
            if (outQty.compareTo(d.getQuantity()) < 0) throw new BusinessException("调出仓库存不足：商品ID " + d.getProductId() + " 当前 " + outQty + "，需调拨 " + d.getQuantity());
            BigDecimal costPrice = outInv.getCostPrice() != null ? outInv.getCostPrice() : BigDecimal.ZERO;
            BigDecimal amountMove = costPrice.multiply(d.getQuantity()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal newOutQty = outQty.subtract(d.getQuantity());
            BigDecimal newOutAmount = (outInv.getAmount() != null ? outInv.getAmount() : BigDecimal.ZERO).subtract(amountMove);
            outInv.setQuantity(newOutQty);
            outInv.setAmount(newOutAmount);
            inventoryMapper.updateById(outInv);
            BizInventoryLog logOut = new BizInventoryLog();
            logOut.setWarehouseId(order.getOutWarehouseId());
            logOut.setProductId(d.getProductId());
            logOut.setBizType("transfer_out");
            logOut.setBizNo(order.getTransferNo());
            logOut.setBizDetailId(d.getId());
            logOut.setQuantityChange(d.getQuantity().negate());
            logOut.setQuantityAfter(newOutQty);
            logOut.setCostPrice(costPrice);
            logOut.setAmountChange(amountMove.negate());
            logOut.setAmountAfter(newOutAmount);
            logOut.setBizDate(bizDate);
            inventoryLogMapper.insert(logOut);

            BizInventory inInv = inventoryMapper.selectByWarehouseAndProduct(order.getInWarehouseId(), d.getProductId());
            BigDecimal inQty = BigDecimal.ZERO;
            BigDecimal inAmount = BigDecimal.ZERO;
            if (inInv != null) {
                inQty = inInv.getQuantity() != null ? inInv.getQuantity() : BigDecimal.ZERO;
                inAmount = inInv.getAmount() != null ? inInv.getAmount() : BigDecimal.ZERO;
            }
            BigDecimal newInQty = inQty.add(d.getQuantity());
            BigDecimal newInAmount = inAmount.add(amountMove);
            BigDecimal newInCost = newInQty.compareTo(BigDecimal.ZERO) == 0 ? costPrice : newInAmount.divide(newInQty, 4, RoundingMode.HALF_UP);
            if (inInv == null) {
                inInv = new BizInventory();
                inInv.setWarehouseId(order.getInWarehouseId());
                inInv.setProductId(d.getProductId());
                inInv.setQuantity(newInQty);
                inInv.setCostPrice(newInCost);
                inInv.setAmount(newInAmount);
                inInv.setLockQuantity(BigDecimal.ZERO);
                inventoryMapper.insert(inInv);
            } else {
                inInv.setQuantity(newInQty);
                inInv.setCostPrice(newInCost);
                inInv.setAmount(newInAmount);
                inventoryMapper.updateById(inInv);
            }
            BizInventoryLog logIn = new BizInventoryLog();
            logIn.setWarehouseId(order.getInWarehouseId());
            logIn.setProductId(d.getProductId());
            logIn.setBizType("transfer_in");
            logIn.setBizNo(order.getTransferNo());
            logIn.setBizDetailId(d.getId());
            logIn.setQuantityChange(d.getQuantity());
            logIn.setQuantityAfter(newInQty);
            logIn.setCostPrice(costPrice);
            logIn.setAmountChange(amountMove);
            logIn.setAmountAfter(newInAmount);
            logIn.setBizDate(bizDate);
            inventoryLogMapper.insert(logIn);
        }
    }
}
