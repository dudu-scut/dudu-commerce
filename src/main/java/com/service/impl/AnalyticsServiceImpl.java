package com.service.impl;

import com.dao.AnalyticsDao;
import com.entity.*;
import com.entity.AddressEntity;
import com.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

@Service("analyticsService")
public class AnalyticsServiceImpl implements AnalyticsService {

    @Autowired
    private AnalyticsDao analyticsDao;

    @Autowired
    private AddressService addressService;

    @Autowired
    private SalesPredictionService salesPredictionService;

    @Override
    public Map<String, Object> getUserProfiling() {
        Map<String, Object> result = new HashMap<>();

        // 1. 地域分布：从 address 表提取省级地域
        @SuppressWarnings("rawtypes")
        List<AddressEntity> addressList = addressService.selectList(null);
        Map<String, Integer> regionMap = new HashMap<>();
        for (AddressEntity addr : addressList) {
            String region = extractProvince(addr.getAddress());
            regionMap.put(region, regionMap.getOrDefault(region, 0) + 1);
        }
        List<Map<String, Object>> regionDistribution = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : regionMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", entry.getKey());
            item.put("value", entry.getValue());
            regionDistribution.add(item);
        }
        result.put("regionDistribution", regionDistribution);

        // 2. 购买力分层
        List<Map<String, Object>> spendData = analyticsDao.selectUserSpend();
        List<Double> spendList = new ArrayList<>();
        if (spendData != null) for (Map<String, Object> row : spendData) {
            Number total = (Number) row.get("total_spend");
            if (total != null) spendList.add(total.doubleValue());
        }

        int high = 0, medium = 0, low = 0;
        if (!spendList.isEmpty()) {
            Collections.sort(spendList);
            int n = spendList.size();
            double p33 = spendList.get(Math.max(0, n / 3));
            double p66 = spendList.get(Math.min(n - 1, n * 2 / 3));
            for (double s : spendList) {
                if (s >= p66) high++;
                else if (s >= p33) medium++;
                else low++;
            }
        }

        List<Map<String, Object>> purchasingPower = new ArrayList<>();
        purchasingPower.add(createMap("name", "高购买力", "value", high));
        purchasingPower.add(createMap("name", "中购买力", "value", medium));
        purchasingPower.add(createMap("name", "低购买力", "value", low));
        result.put("purchasingPower", purchasingPower);

        // 3. 偏好分类
        List<Map<String, Object>> categoryStats = analyticsDao.selectCategoryStats();
        List<Map<String, Object>> preferences = new ArrayList<>();
        if (categoryStats != null) for (Map<String, Object> row : categoryStats) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", row.get("goods_category"));
            Number cnt = (Number) row.get("cnt");
            item.put("value", cnt != null ? cnt.longValue() : 0);
            preferences.add(item);
        }
        preferences.sort((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")));
        result.put("preferences", preferences);

        return result;
    }

    @Override
    public List<Map<String, Object>> getSalesTrend(String period, String startDate, String endDate) {
        Map<String, Object> params = new HashMap<>();
        if (startDate != null && !startDate.isEmpty()) params.put("startDate", startDate);
        if (endDate != null && !endDate.isEmpty()) params.put("endDate", endDate + " 23:59:59");

        List<Map<String, Object>> rawData;
        switch (period != null ? period : "day") {
            case "week":
                rawData = analyticsDao.selectWeeklySales(params);
                break;
            case "month":
                rawData = analyticsDao.selectMonthlySales(params);
                break;
            default:
                rawData = analyticsDao.selectDailySales(params);
                break;
        }

        if (rawData == null) return new ArrayList<>();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rawData) {
            Map<String, Object> item = new HashMap<>();
            if ("week".equals(period)) {
                Number y = (Number) row.get("year");
                Number w = (Number) row.get("period_label");
                item.put("period", (y != null ? y.intValue() : "") + "-W" + (w != null ? w.intValue() : ""));
            } else if ("month".equals(period)) {
                Number y = (Number) row.get("year");
                Number m = (Number) row.get("period_label");
                item.put("period", (y != null ? y.intValue() : "") + "-" + String.format("%02d", m != null ? m.intValue() : 0));
            } else {
                item.put("period", row.get("period_label"));
            }
            Number sales = (Number) row.get("total_sales");
            Number count = (Number) row.get("order_count");
            item.put("totalSales", sales != null ? Math.round(sales.doubleValue() * 100.0) / 100.0 : 0);
            item.put("orderCount", count != null ? count.longValue() : 0);
            result.add(item);
        }
        return result;
    }

    @Override
    public Map<String, Object> predictSales(int days) {
        Map<String, Object> result = new HashMap<>();

        List<Map<String, Object>> dailySales = analyticsDao.selectDailySalesCount(null);
        if (dailySales == null || dailySales.size() < 3) {
            result.put("success", false);
            result.put("message", "历史数据不足，无法进行预测（至少需要3天数据）");
            result.put("predictions", new ArrayList<>());
            return result;
        }

        int n = dailySales.size();
        double[] x = new double[n];
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = i + 1;
            Number sales = (Number) dailySales.get(i).get("sales");
            y[i] = sales != null ? sales.doubleValue() : 0;
        }

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < n; i++) {
            sumX += x[i];
            sumY += y[i];
            sumXY += x[i] * y[i];
            sumX2 += x[i] * x[i];
        }
        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double intercept = (sumY - slope * sumX) / n;

        List<Map<String, Object>> predictions = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());

        for (int i = 1; i <= days; i++) {
            double predicted = slope * (n + i) + intercept;
            cal.add(Calendar.DAY_OF_MONTH, 1);
            Map<String, Object> item = new HashMap<>();
            item.put("date", sdf.format(cal.getTime()));
            item.put("predictedValue", Math.max(0, Math.round(predicted * 100.0) / 100.0));
            predictions.add(item);
        }

        try {
            SalesPredictionEntity sp = new SalesPredictionEntity();
            sp.setAnalysisDate(new java.sql.Date(System.currentTimeMillis()));
            sp.setPeriodType("day");
            sp.setPredictedValue((float) Math.max(0, ((Number) predictions.get(0).get("predictedValue")).doubleValue()));
            sp.setModelParams("{\"slope\":" + slope + ",\"intercept\":" + intercept + "}");
            salesPredictionService.insert(sp);
        } catch (Exception ignored) {}

        result.put("success", true);
        result.put("predictions", predictions);
        result.put("modelParams", createMap("slope", Math.round(slope * 10000.0) / 10000.0,
                "intercept", Math.round(intercept * 100.0) / 100.0));
        result.put("historicalData", dailySales);
        return result;
    }

    @Override
    public Map<String, Object> evaluatePrediction() {
        Map<String, Object> result = new HashMap<>();

        List<Map<String, Object>> dailySales = analyticsDao.selectDailySalesCount(null);
        if (dailySales == null || dailySales.size() < 4) {
            result.put("success", false);
            result.put("message", "数据不足，无法评估（至少需要4天数据）");
            return result;
        }

        int n = dailySales.size();
        int trainSize = Math.max(2, n * 7 / 10);
        int testSize = n - trainSize;

        if (testSize < 1) {
            result.put("success", false);
            result.put("message", "测试数据不足");
            return result;
        }

        double[] xTrain = new double[trainSize];
        double[] yTrain = new double[trainSize];
        for (int i = 0; i < trainSize; i++) {
            xTrain[i] = i + 1;
            Number sales = (Number) dailySales.get(i).get("sales");
            yTrain[i] = sales != null ? sales.doubleValue() : 0;
        }

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        for (int i = 0; i < trainSize; i++) {
            sumX += xTrain[i];
            sumY += yTrain[i];
            sumXY += xTrain[i] * yTrain[i];
            sumX2 += xTrain[i] * xTrain[i];
        }
        double slope = (trainSize * sumXY - sumX * sumY) / (trainSize * sumX2 - sumX * sumX);
        double intercept = (sumY - slope * sumX) / trainSize;

        double totalAPE = 0;
        int validCount = 0;
        List<Map<String, Object>> detailList = new ArrayList<>();
        for (int i = 0; i < testSize; i++) {
            int idx = trainSize + i;
            Number actualNum = (Number) dailySales.get(idx).get("sales");
            double actual = actualNum != null ? actualNum.doubleValue() : 0;
            double predicted = slope * (idx + 1) + intercept;

            Map<String, Object> detail = new HashMap<>();
            detail.put("date", dailySales.get(idx).get("d"));
            detail.put("actual", actual);
            detail.put("predicted", Math.round(predicted * 100.0) / 100.0);
            detail.put("error", actual > 0 ? Math.round(Math.abs(actual - predicted) / actual * 10000.0) / 100.0 : 0);
            detailList.add(detail);

            if (actual > 0) {
                totalAPE += Math.abs(actual - predicted) / actual;
                validCount++;
            }
        }

        double mape = validCount > 0 ? totalAPE / validCount * 100 : 0;
        String grade = mape < 10 ? "优秀" : mape < 20 ? "良好" : mape < 50 ? "一般" : "较差";

        result.put("success", true);
        result.put("mape", Math.round(mape * 100.0) / 100.0);
        result.put("grade", grade);
        result.put("trainSize", trainSize);
        result.put("testSize", testSize);
        result.put("details", detailList);
        return result;
    }

    @Override
    public List<Map<String, Object>> getSalesAnomalies(String startDate, String endDate) {
        Map<String, Object> params = new HashMap<>();
        if (startDate != null && !startDate.isEmpty()) params.put("startDate", startDate);
        if (endDate != null && !endDate.isEmpty()) params.put("endDate", endDate + " 23:59:59");

        List<Map<String, Object>> dailyData = analyticsDao.selectDailySales(params);
        if (dailyData == null || dailyData.isEmpty()) return new ArrayList<>();

        int n = dailyData.size();
        double[] values = new double[n];
        for (int i = 0; i < n; i++) {
            Number sales = (Number) dailyData.get(i).get("total_sales");
            values[i] = sales != null ? sales.doubleValue() : 0;
        }
        double mean = 0;
        for (double v : values) mean += v;
        mean /= n;

        double variance = 0;
        for (double v : values) variance += (v - mean) * (v - mean);
        double stddev = Math.sqrt(variance / n);
        if (stddev == 0) stddev = 1;

        List<Map<String, Object>> anomalies = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double zScore = (values[i] - mean) / stddev;
            if (Math.abs(zScore) > 2) {
                Map<String, Object> item = new HashMap<>();
                item.put("date", dailyData.get(i).get("period_label"));
                item.put("sales", values[i]);
                item.put("zScore", Math.round(zScore * 100.0) / 100.0);
                item.put("type", zScore > 0 ? "异常高峰" : "异常低谷");
                item.put("expectedAvg", Math.round(mean * 100.0) / 100.0);
                anomalies.add(item);
            }
        }
        return anomalies;
    }

    @Override
    public Map<String, Object> getRealtimeMonitor() {
        Map<String, Object> result = new HashMap<>();

        Map<String, Object> todayStats = analyticsDao.selectTodayStats();
        Map<String, Object> avgStats = analyticsDao.selectAvgDailyStats();

        double todaySales = 0;
        long todayOrders = 0;
        if (todayStats != null) {
            todaySales = ((Number) todayStats.getOrDefault("today_sales", 0)).doubleValue();
            todayOrders = ((Number) todayStats.getOrDefault("today_orders", 0)).longValue();
        }

        double avgDailySales = 0;
        double avgDailyOrders = 0;
        if (avgStats != null) {
            avgDailySales = ((Number) avgStats.getOrDefault("avg_daily_sales", 0)).doubleValue();
            avgDailyOrders = ((Number) avgStats.getOrDefault("avg_daily_orders", 0)).doubleValue();
        }

        List<Map<String, Object>> allDaily = analyticsDao.selectDailySalesCount(null);
        double stddev = 0;
        if (allDaily != null && allDaily.size() > 1) {
            double[] vals = new double[allDaily.size()];
            for (int i = 0; i < allDaily.size(); i++) {
                Number s = (Number) allDaily.get(i).get("sales");
                vals[i] = s != null ? s.doubleValue() : 0;
            }
            double m = 0;
            for (double v : vals) m += v;
            m /= vals.length;
            double v = 0;
            for (double val : vals) v += (val - m) * (val - m);
            stddev = Math.sqrt(v / vals.length);
        }

        boolean isAnomaly = avgDailySales > 0 && stddev > 0 &&
                Math.abs(todaySales - avgDailySales) > 2 * stddev;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        result.put("todaySales", todaySales);
        result.put("todayOrders", todayOrders);
        result.put("avgDailySales", Math.round(avgDailySales * 100.0) / 100.0);
        result.put("avgDailyOrders", Math.round(avgDailyOrders * 100.0) / 100.0);
        result.put("stddev", Math.round(stddev * 100.0) / 100.0);
        result.put("isAnomaly", isAnomaly);
        result.put("status", isAnomaly ? "异常" : "正常");
        result.put("date", sdf.format(new Date()));
        result.put("deviation", avgDailySales > 0 ?
                Math.round((todaySales - avgDailySales) / avgDailySales * 10000.0) / 100.0 : 0);
        return result;
    }

    @Override
    public List<Map<String, Object>> getSalesRanking(String period, int limit) {
        Map<String, Object> params = new HashMap<>();
        if (period != null && !period.isEmpty()) params.put("period", period);
        params.put("limit", Math.max(1, limit));

        List<Map<String, Object>> ranking = analyticsDao.selectSalesRanking(params);
        return ranking != null ? ranking : new ArrayList<>();
    }

    private String extractProvince(String address) {
        if (address == null || address.isEmpty()) return "未知";
        String[] keywords = {"省", "自治区", "市"};
        for (String kw : keywords) {
            int idx = address.indexOf(kw);
            if (idx > 0) {
                int start = idx;
                while (start > 0 && address.charAt(start - 1) != ' ') {
                    start--;
                }
                return address.substring(start, idx + kw.length());
            }
        }
        if (address.length() >= 2) {
            return address.substring(0, Math.min(4, address.length()));
        }
        return address;
    }

    private Map<String, Object> createMap(Object... kv) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put((String) kv[i], kv[i + 1]);
        }
        return map;
    }
}
