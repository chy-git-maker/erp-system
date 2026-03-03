package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.entity.BizFundAccount;
import com.erp.entity.BizFundFlow;
import com.erp.entity.BizFundTransfer;
import com.erp.entity.BizPurchaseOrder;
import com.erp.entity.BizPurchasePayment;
import com.erp.entity.BizSalesReceipt;
import com.erp.mapper.BizFundAccountMapper;
import com.erp.mapper.BizFundFlowMapper;
import com.erp.mapper.BizPurchaseInboundMapper;
import com.erp.mapper.BizPurchaseOrderMapper;
import com.erp.mapper.BizSalesOrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 资金与业务同步：采购付款、销售收款、资金转账确认时更新账户余额并写入资金流水。
 */
@Service
public class FundSyncService {

    @Autowired
    private BizFundAccountMapper fundAccountMapper;
    @Autowired
    private BizFundFlowMapper fundFlowMapper;
    @Autowired
    private BizPurchaseOrderMapper bizPurchaseOrderMapper;
    @Autowired
    private BizPurchaseInboundMapper bizPurchaseInboundMapper;
    @Autowired
    private BizSalesOrderMapper bizSalesOrderMapper;

    /** 采购付款确认：写入支出流水（amount 为负），账户余额以该账户资金流水 SUM(amount) 回写，与资金流水模块一致 */
    @Transactional(rollbackFor = Exception.class)
    public void applyPurchasePayment(BizPurchasePayment payment, Long operatorId) {
        if (payment == null || payment.getFundAccountId() == null || payment.getAmount() == null) return;
        BizFundAccount account = fundAccountMapper.selectById(payment.getFundAccountId());
        if (account == null) throw new BusinessException("资金账户不存在");
        BigDecimal curSum = fundFlowMapper.sumAmountByAccountId(payment.getFundAccountId());
        BigDecimal curBalance = curSum != null ? curSum : BigDecimal.ZERO;
        BigDecimal newBalance = curBalance.add(payment.getAmount().negate());
        BizFundFlow flow = new BizFundFlow();
        flow.setFlowNo("FL" + System.currentTimeMillis() + "_" + payment.getId());
        flow.setFundAccountId(payment.getFundAccountId());
        flow.setFlowType("purchase_payment");
        flow.setAmount(payment.getAmount().negate());
        flow.setBalanceAfter(newBalance);
        flow.setBizType("purchase_payment");
        flow.setBizNo(payment.getPaymentNo());
        flow.setBizId(payment.getId());
        flow.setFlowDate(payment.getPaymentDate() != null ? payment.getPaymentDate() : new Date());
        flow.setRemark(payment.getRemark());
        flow.setCreateBy(operatorId);
        fundFlowMapper.insert(flow);
        fundAccountMapper.updateBalance(payment.getFundAccountId(), newBalance);
        // 采购付款与采购订单已付款相呼应：可付金额以采购入库已确认金额为准，已付不能超过入库金额
        if (StringUtils.hasText(payment.getPurchaseOrderIds()) && payment.getAmount() != null && payment.getAmount().compareTo(BigDecimal.ZERO) > 0) {
            String firstId = payment.getPurchaseOrderIds().split(",")[0].trim();
            if (!firstId.isEmpty()) {
                try {
                    Long orderId = Long.parseLong(firstId);
                    BizPurchaseOrder order = bizPurchaseOrderMapper.selectById(orderId);
                    if (order != null) {
                        BigDecimal inboundTotal = bizPurchaseInboundMapper.sumTotalAmountByPurchaseOrderId(orderId);
                        BigDecimal paid = order.getPaidAmount() != null ? order.getPaidAmount() : BigDecimal.ZERO;
                        if (paid.add(payment.getAmount()).compareTo(inboundTotal) > 0)
                            throw new BusinessException("该订单已付金额与本次付款合计不能超过采购入库金额（入库金额：" + inboundTotal + "，已付：" + paid + "）");
                    }
                    bizPurchaseOrderMapper.addPaidAmount(orderId, payment.getAmount());
                } catch (NumberFormatException ignored) { }
            }
        }
    }

    /** 销售收款确认：写入收入流水（amount 为正），账户余额以该账户资金流水 SUM(amount) 回写，与资金流水模块一致 */
    @Transactional(rollbackFor = Exception.class)
    public void applySalesReceipt(BizSalesReceipt receipt, Long operatorId) {
        if (receipt == null || receipt.getFundAccountId() == null || receipt.getAmount() == null) return;
        BizFundAccount account = fundAccountMapper.selectById(receipt.getFundAccountId());
        if (account == null) throw new BusinessException("资金账户不存在");
        BigDecimal curSum = fundFlowMapper.sumAmountByAccountId(receipt.getFundAccountId());
        BigDecimal curBalance = curSum != null ? curSum : BigDecimal.ZERO;
        BigDecimal newBalance = curBalance.add(receipt.getAmount());
        BizFundFlow flow = new BizFundFlow();
        flow.setFlowNo("FL" + System.currentTimeMillis() + "_" + receipt.getId());
        flow.setFundAccountId(receipt.getFundAccountId());
        flow.setFlowType("sales_receipt");
        flow.setAmount(receipt.getAmount());
        flow.setBalanceAfter(newBalance);
        flow.setBizType("sales_receipt");
        flow.setBizNo(receipt.getReceiptNo());
        flow.setBizId(receipt.getId());
        flow.setFlowDate(receipt.getReceiptDate() != null ? receipt.getReceiptDate() : new Date());
        flow.setRemark(receipt.getRemark());
        flow.setCreateBy(operatorId);
        fundFlowMapper.insert(flow);
        fundAccountMapper.updateBalance(receipt.getFundAccountId(), newBalance);
        // 销售收款与销售订单关联：有订单付款即记录到收款模块；确认收款时回写关联订单的已收金额
        if (StringUtils.hasText(receipt.getSalesOrderIds()) && receipt.getAmount() != null) {
            String firstId = receipt.getSalesOrderIds().split(",")[0].trim();
            if (!firstId.isEmpty()) {
                try {
                    Long orderId = Long.parseLong(firstId);
                    bizSalesOrderMapper.addReceivedAmount(orderId, receipt.getAmount());
                } catch (NumberFormatException ignored) { }
            }
        }
    }

    /** 资金转账确认：转出/转入各写一条流水，余额以资金流水 SUM(amount) 回写，与资金流水模块一致 */
    @Transactional(rollbackFor = Exception.class)
    public void applyFundTransfer(BizFundTransfer transfer, Long operatorId) {
        if (transfer == null || transfer.getOutAccountId() == null || transfer.getInAccountId() == null || transfer.getAmount() == null) return;
        if (transfer.getOutAccountId().equals(transfer.getInAccountId())) throw new BusinessException("转出账户与转入账户不能相同");
        BizFundAccount outAccount = fundAccountMapper.selectById(transfer.getOutAccountId());
        BizFundAccount inAccount = fundAccountMapper.selectById(transfer.getInAccountId());
        if (outAccount == null || inAccount == null) throw new BusinessException("资金账户不存在");
        // 以该账户流水汇总校验余额（收入减支出）
        BigDecimal outBalanceFromFlow = fundFlowMapper.sumAmountByAccountId(transfer.getOutAccountId());
        BigDecimal inBalanceFromFlow = fundFlowMapper.sumAmountByAccountId(transfer.getInAccountId());
        BigDecimal outBalance = outBalanceFromFlow != null ? outBalanceFromFlow : BigDecimal.ZERO;
        BigDecimal inBalance = inBalanceFromFlow != null ? inBalanceFromFlow : BigDecimal.ZERO;
        if (outBalance.subtract(transfer.getAmount()).compareTo(BigDecimal.ZERO) < 0) throw new BusinessException("转出账户余额不足");
        BigDecimal newOutBalance = outBalance.subtract(transfer.getAmount());
        BigDecimal newInBalance = inBalance.add(transfer.getAmount());
        Date flowDate = transfer.getTransferDate() != null ? transfer.getTransferDate() : new Date();
        String suffix = "_" + transfer.getId();
        BizFundFlow flowOut = new BizFundFlow();
        flowOut.setFlowNo("FL" + System.currentTimeMillis() + suffix + "O");
        flowOut.setFundAccountId(transfer.getOutAccountId());
        flowOut.setFlowType("transfer_out");
        flowOut.setAmount(transfer.getAmount().negate());
        flowOut.setBalanceAfter(newOutBalance);
        flowOut.setBizType("fund_transfer");
        flowOut.setBizNo(transfer.getTransferNo());
        flowOut.setBizId(transfer.getId());
        flowOut.setOppositeAccountId(transfer.getInAccountId());
        flowOut.setFlowDate(flowDate);
        flowOut.setRemark(transfer.getRemark());
        flowOut.setCreateBy(operatorId);
        fundFlowMapper.insert(flowOut);
        BizFundFlow flowIn = new BizFundFlow();
        flowIn.setFlowNo("FL" + System.currentTimeMillis() + suffix + "I");
        flowIn.setFundAccountId(transfer.getInAccountId());
        flowIn.setFlowType("transfer_in");
        flowIn.setAmount(transfer.getAmount());
        flowIn.setBalanceAfter(newInBalance);
        flowIn.setBizType("fund_transfer");
        flowIn.setBizNo(transfer.getTransferNo());
        flowIn.setBizId(transfer.getId());
        flowIn.setOppositeAccountId(transfer.getOutAccountId());
        flowIn.setFlowDate(flowDate);
        flowIn.setRemark(transfer.getRemark());
        flowIn.setCreateBy(operatorId);
        fundFlowMapper.insert(flowIn);
        // 按流水汇总回写两账户余额
        BigDecimal sumOut = fundFlowMapper.sumAmountByAccountId(transfer.getOutAccountId());
        BigDecimal sumIn = fundFlowMapper.sumAmountByAccountId(transfer.getInAccountId());
        fundAccountMapper.updateBalance(transfer.getOutAccountId(), sumOut != null ? sumOut : BigDecimal.ZERO);
        fundAccountMapper.updateBalance(transfer.getInAccountId(), sumIn != null ? sumIn : BigDecimal.ZERO);
    }
}
