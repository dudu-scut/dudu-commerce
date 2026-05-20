package com.service;

import java.util.List;
import java.util.Map;

/**
 * 数据分析服务
 */
public interface AnalyticsService {

    /**
     * 用户画像：地域分布、购买力分层、偏好分类
     */
    Map<String, Object> getUserProfiling();

    /**
     * 销售趋势（日/周/月）
     */
    List<Map<String, Object>> getSalesTrend(String period, String startDate, String endDate);

    /**
     * 销售预测（线性回归）
     */
    Map<String, Object> predictSales(int days);

    /**
     * 预测评估（MAPE）
     */
    Map<String, Object> evaluatePrediction();

    /**
     * 销售异常检测（Z-score）
     */
    List<Map<String, Object>> getSalesAnomalies(String startDate, String endDate);

    /**
     * 实时监控
     */
    Map<String, Object> getRealtimeMonitor();

    /**
     * 商品销售排行榜
     */
    List<Map<String, Object>> getSalesRanking(String period, int limit);
}
