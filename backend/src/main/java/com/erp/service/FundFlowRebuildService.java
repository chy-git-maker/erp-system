package com.erp.service;

import com.erp.entity.BizFundAccount;
import com.erp.entity.BizFundFlow;
import com.erp.entity.BizFundTransfer;
import com.erp.entity.BizPurchasePayment;
import com.erp.entity.BizSalesReceipt;
import com.erp.mapper.BizFundAccountMapper;
import com.erp.mapper.BizFundFlowMapper;
import com.erp.mapper.BizFundTransferMapper;
import com.erp.mapper.BizPurchasePaymentMapper;
import com.erp.mapper.BizSalesReceiptMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 资金流水重建：清空资金流水表，从采购付款、销售收款、转账模块的已确认数据重新回填流水，
 * 并按各账户流水 SUM(amount) 回写资金账户余额，使余额与资金流水模块一致（收入减支出）。
 */
@Service
public class FundFlowRebuildService {

    @Autowired
    private BizFundFlowMapper fundFlowMapper;
    @Autowired
    private BizFundAccountMapper fundAccountMapper;
    @Autowired
    private BizPurchasePaymentMapper purchasePaymentMapper;
    @Autowired
    private BizSalesReceiptMapper salesReceiptMapper;
    @Autowired
    private BizFundTransferMapper fundTransferMapper;

    /** 可排序的待插入流水项：按 (flowDate, sortOrder) 排序后按账户累计余额 */
    private static class FlowRow {
        final BizFundFlow flow;
        final Date flowDate;
        final int sortOrder; // 0=付款 1=收款 2=转出 3=转入

        FlowRow(BizFundFlow flow, Date flowDate, int sortOrder) {
            this.flow = flow;
            this.flowDate = flowDate;
            this.sortOrder = sortOrder;
        }

        Date getFlowDate() { return flowDate; }
        int getSortOrder() { return sortOrder; }
    }

    @Transactional(rollbackFor = Exception.class)
    public int rebuild() {
        fundFlowMapper.deleteAll();

        List<FlowRow> rows = new ArrayList<>();

        Date d;
        for (BizPurchasePayment p : purchasePaymentMapper.selectAllConfirmed()) {
            d = p.getPaymentDate() != null ? p.getPaymentDate() : p.getCreateTime();
            BizFundFlow f = new BizFundFlow();
            f.setFlowNo("FL_R_P" + p.getId());
            f.setFundAccountId(p.getFundAccountId());
            f.setFlowType("purchase_payment");
            f.setAmount(p.getAmount() != null ? p.getAmount().negate() : BigDecimal.ZERO);
            f.setBizType("purchase_payment");
            f.setBizNo(p.getPaymentNo());
            f.setBizId(p.getId());
            f.setFlowDate(d);
            f.setRemark(p.getRemark());
            f.setCreateBy(p.getCreateBy());
            rows.add(new FlowRow(f, d, 0));
        }

        for (BizSalesReceipt r : salesReceiptMapper.selectAllConfirmed()) {
            d = r.getReceiptDate() != null ? r.getReceiptDate() : r.getCreateTime();
            BizFundFlow f = new BizFundFlow();
            f.setFlowNo("FL_R_S" + r.getId());
            f.setFundAccountId(r.getFundAccountId());
            f.setFlowType("sales_receipt");
            f.setAmount(r.getAmount() != null ? r.getAmount() : BigDecimal.ZERO);
            f.setBizType("sales_receipt");
            f.setBizNo(r.getReceiptNo());
            f.setBizId(r.getId());
            f.setFlowDate(d);
            f.setRemark(r.getRemark());
            f.setCreateBy(r.getCreateBy());
            rows.add(new FlowRow(f, d, 1));
        }

        for (BizFundTransfer t : fundTransferMapper.selectAllConfirmed()) {
            d = t.getTransferDate() != null ? t.getTransferDate() : t.getCreateTime();
            BizFundFlow out = new BizFundFlow();
            out.setFlowNo("FL_R_T" + t.getId() + "_O");
            out.setFundAccountId(t.getOutAccountId());
            out.setFlowType("transfer_out");
            out.setAmount(t.getAmount() != null ? t.getAmount().negate() : BigDecimal.ZERO);
            out.setBizType("fund_transfer");
            out.setBizNo(t.getTransferNo());
            out.setBizId(t.getId());
            out.setOppositeAccountId(t.getInAccountId());
            out.setFlowDate(d);
            out.setRemark(t.getRemark());
            out.setCreateBy(t.getCreateBy());
            rows.add(new FlowRow(out, d, 2));

            BizFundFlow in = new BizFundFlow();
            in.setFlowNo("FL_R_T" + t.getId() + "_I");
            in.setFundAccountId(t.getInAccountId());
            in.setFlowType("transfer_in");
            in.setAmount(t.getAmount() != null ? t.getAmount() : BigDecimal.ZERO);
            in.setBizType("fund_transfer");
            in.setBizNo(t.getTransferNo());
            in.setBizId(t.getId());
            in.setOppositeAccountId(t.getOutAccountId());
            in.setFlowDate(d);
            in.setRemark(t.getRemark());
            in.setCreateBy(t.getCreateBy());
            rows.add(new FlowRow(in, d, 3));
        }

        rows.sort(Comparator
                .comparing(FlowRow::getFlowDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(FlowRow::getSortOrder)
                .thenComparing(r -> r.flow.getBizId() != null ? r.flow.getBizId() : 0L));

        Map<Long, BigDecimal> balanceByAccount = new HashMap<>();
        for (FlowRow row : rows) {
            Long aid = row.flow.getFundAccountId();
            BigDecimal bal = balanceByAccount.getOrDefault(aid, BigDecimal.ZERO);
            BigDecimal amt = row.flow.getAmount() != null ? row.flow.getAmount() : BigDecimal.ZERO;
            bal = bal.add(amt);
            balanceByAccount.put(aid, bal);
            row.flow.setBalanceAfter(bal);
            fundFlowMapper.insert(row.flow);
        }

        // 按资金流水 SUM(amount) 回写各资金账户余额，与资金流水模块一致
        for (BizFundAccount a : fundAccountMapper.selectAll()) {
            if (a.getId() == null) continue;
            BigDecimal sum = fundFlowMapper.sumAmountByAccountId(a.getId());
            fundAccountMapper.updateBalance(a.getId(), sum != null ? sum : BigDecimal.ZERO);
        }

        return rows.size();
    }
}
