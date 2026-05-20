package com.dao;

import java.util.List;
import java.util.Map;

/**
 * 数据分析查询
 */
public interface AnalyticsDao {

    List<Map<String, Object>> selectDailySales(Map<String, Object> params);

    List<Map<String, Object>> selectWeeklySales(Map<String, Object> params);

    List<Map<String, Object>> selectMonthlySales(Map<String, Object> params);

    List<Map<String, Object>> selectDailySalesCount(Map<String, Object> params);

    Map<String, Object> selectTodayStats();

    Map<String, Object> selectAvgDailyStats();

    List<Map<String, Object>> selectSalesRanking(Map<String, Object> params);

    List<Map<String, Object>> selectBrowsedUserIds(Map<String, Object> params);

    List<Map<String, Object>> selectPurchaseByUserIds(List<Long> userIds);

    List<Map<String, Object>> selectUserCategoryMatrix();

    List<Map<String, Object>> selectCategoryStats();

    List<Map<String, Object>> selectUserSpend();
}
