package com.erp.mapper;

import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface DashboardMapper {
    BigDecimal sumSalesAmount(@Param("startDate") String startDate, @Param("endDate") String endDate);
    BigDecimal sumPurchaseAmount(@Param("startDate") String startDate, @Param("endDate") String endDate);
    BigDecimal sumInventoryAmount();
    BigDecimal sumFundBalance();
    List<Map<String, Object>> topCustomerBySales(@Param("limit") int limit);
    List<Map<String, Object>> salesTrend(@Param("startDate") String startDate, @Param("endDate") String endDate);
    List<Map<String, Object>> purchaseTrend(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
