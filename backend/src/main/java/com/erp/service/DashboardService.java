package com.erp.service;

import com.erp.mapper.DashboardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private DashboardMapper dashboardMapper;

    public Map<String, Object> stats(String startDate, String endDate) {
        if (startDate == null || startDate.isEmpty()) {
            startDate = LocalDate.now().minusMonths(1).toString();
        }
        if (endDate == null || endDate.isEmpty()) {
            endDate = LocalDate.now().toString();
        }
        BigDecimal sales = dashboardMapper.sumSalesAmount(startDate, endDate);
        BigDecimal purchase = dashboardMapper.sumPurchaseAmount(startDate, endDate);
        BigDecimal inventoryCost = dashboardMapper.sumInventoryAmount();
        // 资金总额 = 各资金账户余额合计，与资金管理-资金账户模块同步
        BigDecimal fundBalance = dashboardMapper.sumFundBalance();
        if (fundBalance == null) fundBalance = BigDecimal.ZERO;
        BigDecimal salesVal = sales != null ? sales : BigDecimal.ZERO;
        BigDecimal purchaseVal = purchase != null ? purchase : BigDecimal.ZERO;
        List<Map<String, Object>> topCustomer = dashboardMapper.topCustomerBySales(10);
        List<Map<String, Object>> salesTrend = dashboardMapper.salesTrend(startDate, endDate);
        List<Map<String, Object>> purchaseTrend = dashboardMapper.purchaseTrend(startDate, endDate);
        Map<String, Object> map = new HashMap<>();
        map.put("salesAmount", salesVal);
        map.put("purchaseAmount", purchaseVal);
        map.put("inventoryCost", inventoryCost);
        map.put("fundBalance", fundBalance);
        map.put("topCustomer", topCustomer);
        map.put("salesTrend", salesTrend);
        map.put("purchaseTrend", purchaseTrend);
        map.put("startDate", startDate);
        map.put("endDate", endDate);
        return map;
    }
}
