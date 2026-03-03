package com.erp.config;

import com.erp.entity.BizFundAccount;
import com.erp.mapper.BizFundAccountMapper;
import com.erp.mapper.SysUserMapper;
import com.erp.mapper.SysRoleMapper;
import com.erp.entity.SysUser;
import com.erp.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 首次启动时若不存在 admin 则创建（密码 admin123，超级管理员）；
 * 若不存在 user 则创建（密码 user123，普通用户，仅业务菜单无系统管理）；
 * 若资金账户表为空则插入默认账户（与资金流水模块一致：基本户、现金、支付宝，并增加微信、备用账户）。
 */
@Component
public class DataInitRunner implements ApplicationRunner {

    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private SysRoleMapper sysRoleMapper;
    @Autowired
    private BizFundAccountMapper bizFundAccountMapper;

    private static final long ROLE_SUPER_ADMIN = 1L;
    private static final long ROLE_NORMAL_USER = 7L;

    @Override
    public void run(ApplicationArguments args) {
        initAdmin();
        initNormalUser();
        initFundAccounts();
    }

    private void initAdmin() {
        if (sysUserMapper.selectByUsername("admin", 0) != null) {
            return;
        }
        SysUser admin = new SysUser();
        admin.setUsername("admin");
        admin.setPassword(PasswordUtil.encode("admin123"));
        admin.setRealName("系统管理员");
        admin.setDeptId(null);
        admin.setStatus(1);
        admin.setCreateBy(1L);
        try {
            sysUserMapper.insert(admin);
            if (admin.getId() != null) {
                try {
                    sysRoleMapper.insertUserRole(admin.getId(), ROLE_SUPER_ADMIN);
                } catch (Exception ignore) { /* 角色可能不存在 */ }
            }
        } catch (Exception e) {
            // 可能表未建或已存在
        }
    }

    private void initNormalUser() {
        if (sysUserMapper.selectByUsername("user", 0) != null) {
            return;
        }
        SysUser user = new SysUser();
        user.setUsername("user");
        user.setPassword(PasswordUtil.encode("user123"));
        user.setRealName("普通用户");
        user.setDeptId(null);
        user.setStatus(1);
        user.setCreateBy(1L);
        try {
            sysUserMapper.insert(user);
            if (user.getId() != null) {
                try {
                    sysRoleMapper.insertUserRole(user.getId(), ROLE_NORMAL_USER);
                } catch (Exception ignore) { /* 角色 7 可能不存在，需先执行 init_data.sql */ }
            }
        } catch (Exception e) {
            // 忽略
        }
    }

    /** 若资金账户表无数据，则按资金流水模块所需插入默认账户（基本户、现金、支付宝），并添加微信、备用等其他账户 */
    private void initFundAccounts() {
        try {
            if (bizFundAccountMapper.selectCount() > 0) {
                return;
            }
            long createBy = 1L;
            BigDecimal zero = BigDecimal.ZERO;

            // 与资金流水/采购付款/销售收款/转账一致的账户
            BizFundAccount acc1 = new BizFundAccount();
            acc1.setAccountCode("ACC01");
            acc1.setAccountName("公司基本户");
            acc1.setAccountType("bank");
            acc1.setBankName("中国工商银行XX支行");
            acc1.setBankAccount("6222021234567890");
            acc1.setBalance(zero);
            acc1.setStatus(1);
            acc1.setRemark("对公主账户，用于采购付款、销售收款、资金流水");
            acc1.setCreateBy(createBy);
            bizFundAccountMapper.insert(acc1);

            BizFundAccount acc2 = new BizFundAccount();
            acc2.setAccountCode("ACC02");
            acc2.setAccountName("现金账户");
            acc2.setAccountType("cash");
            acc2.setBalance(zero);
            acc2.setStatus(1);
            acc2.setRemark("现金，可与基本户互转、资金流水");
            acc2.setCreateBy(createBy);
            bizFundAccountMapper.insert(acc2);

            BizFundAccount acc3 = new BizFundAccount();
            acc3.setAccountCode("ACC03");
            acc3.setAccountName("支付宝企业号");
            acc3.setAccountType("alipay");
            acc3.setBankAccount("企业支付宝");
            acc3.setBalance(zero);
            acc3.setStatus(1);
            acc3.setRemark("线上收款、资金流水");
            acc3.setCreateBy(createBy);
            bizFundAccountMapper.insert(acc3);

            // 其他账户
            BizFundAccount acc4 = new BizFundAccount();
            acc4.setAccountCode("ACC04");
            acc4.setAccountName("微信企业号");
            acc4.setAccountType("wechat");
            acc4.setBankAccount("企业微信支付");
            acc4.setBalance(zero);
            acc4.setStatus(1);
            acc4.setRemark("微信收款");
            acc4.setCreateBy(createBy);
            bizFundAccountMapper.insert(acc4);

            BizFundAccount acc5 = new BizFundAccount();
            acc5.setAccountCode("ACC05");
            acc5.setAccountName("备用账户");
            acc5.setAccountType("other");
            acc5.setBalance(zero);
            acc5.setStatus(1);
            acc5.setRemark("其他/备用");
            acc5.setCreateBy(createBy);
            bizFundAccountMapper.insert(acc5);
        } catch (Exception e) {
            // 表未建或已存在等，忽略
        }
    }
}
