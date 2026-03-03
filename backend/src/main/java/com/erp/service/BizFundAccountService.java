package com.erp.service;

import com.erp.common.BusinessException;
import com.erp.common.PageResult;
import com.erp.entity.BizFundAccount;
import com.erp.mapper.BizFundAccountMapper;
import com.erp.mapper.BizFundFlowMapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BizFundAccountService {

    @Autowired
    private BizFundAccountMapper bizFundAccountMapper;
    @Autowired
    private BizFundFlowMapper bizFundFlowMapper;

    public PageResult<BizFundAccount> page(int pageNum, int pageSize, String accountType, Integer status) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizFundAccount> list = bizFundAccountMapper.selectPage(accountType, status);
        fillBalanceFromFlow(list);
        return new PageResult<>(list instanceof com.github.pagehelper.Page ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size(), list);
    }

    public List<BizFundAccount> listAll() {
        List<BizFundAccount> list = bizFundAccountMapper.selectAll();
        fillBalanceFromFlow(list);
        return list;
    }

    public BizFundAccount getById(Long id) {
        BizFundAccount account = bizFundAccountMapper.selectById(id);
        if (account != null) {
            BigDecimal balanceFromFlow = bizFundFlowMapper.sumAmountByAccountId(id);
            account.setBalance(balanceFromFlow != null ? balanceFromFlow : BigDecimal.ZERO);
        }
        return account;
    }

    /** 资金账户余额与资金流水一致：余额 = 该账户流水中收入减支出（SUM(amount)） */
    private void fillBalanceFromFlow(List<BizFundAccount> accounts) {
        if (accounts == null) return;
        for (BizFundAccount a : accounts) {
            if (a.getId() == null) continue;
            BigDecimal sum = bizFundFlowMapper.sumAmountByAccountId(a.getId());
            a.setBalance(sum != null ? sum : BigDecimal.ZERO);
        }
    }

    public void save(BizFundAccount entity, Long operatorId) {
        if (!StringUtils.hasText(entity.getAccountCode())) {
            throw new BusinessException("请输入账户编码");
        }
        BizFundAccount exist = bizFundAccountMapper.selectByAccountCode(entity.getAccountCode().trim());
        if (exist != null) {
            throw new BusinessException("账户编码已存在，请使用其他编码");
        }
        entity.setCreateBy(operatorId);
        entity.setStatus(entity.getStatus() != null ? entity.getStatus() : 1);
        entity.setBalance(entity.getBalance() != null ? entity.getBalance() : BigDecimal.ZERO);
        entity.setAccountCode(entity.getAccountCode().trim());
        bizFundAccountMapper.insert(entity);
    }

    public void update(BizFundAccount entity, Long operatorId) {
        if (!StringUtils.hasText(entity.getAccountCode())) {
            throw new BusinessException("请输入账户编码");
        }
        BizFundAccount exist = bizFundAccountMapper.selectByAccountCode(entity.getAccountCode().trim());
        if (exist != null && !exist.getId().equals(entity.getId())) {
            throw new BusinessException("账户编码已存在，请使用其他编码");
        }
        entity.setUpdateBy(operatorId);
        entity.setAccountCode(entity.getAccountCode().trim());
        bizFundAccountMapper.updateById(entity);
    }

    public void deleteById(Long id) {
        bizFundAccountMapper.deleteById(id);
    }
}
