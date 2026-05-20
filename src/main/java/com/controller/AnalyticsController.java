package com.controller;

import java.util.Map;

import com.annotation.IgnoreAuth;
import com.annotation.OperationLog;
import com.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.utils.R;

/**
 * 数据分析
 */
@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    /**
     * 用户画像：地域分布、购买力分层、偏好分类
     */
    @RequestMapping("/userProfiling")
    @IgnoreAuth
    @OperationLog(value = "获取用户画像")
    public R userProfiling() {
        return R.ok().put("data", analyticsService.getUserProfiling());
    }

    /**
     * 销售趋势图（日/周/月）
     */
    @RequestMapping("/salesTrend")
    @IgnoreAuth
    @OperationLog(value = "获取销售趋势")
    public R salesTrend(@RequestParam(defaultValue = "day") String period,
                        @RequestParam(required = false) String startDate,
                        @RequestParam(required = false) String endDate) {
        return R.ok().put("data", analyticsService.getSalesTrend(period, startDate, endDate));
    }

    /**
     * 销售趋势预测
     */
    @RequestMapping("/predictSales")
    @IgnoreAuth
    @OperationLog(value = "销售预测")
    public R predictSales(@RequestParam(defaultValue = "7") int days) {
        return R.ok().put("data", analyticsService.predictSales(days));
    }

    /**
     * 预测评估
     */
    @RequestMapping("/evaluatePrediction")
    @IgnoreAuth
    @OperationLog(value = "预测评估")
    public R evaluatePrediction() {
        return R.ok().put("data", analyticsService.evaluatePrediction());
    }

    /**
     * 销售异常判别
     */
    @RequestMapping("/salesAnomalies")
    @IgnoreAuth
    @OperationLog(value = "销售异常检测")
    public R salesAnomalies(@RequestParam(required = false) String startDate,
                            @RequestParam(required = false) String endDate) {
        return R.ok().put("data", analyticsService.getSalesAnomalies(startDate, endDate));
    }

    /**
     * 实时监控
     */
    @RequestMapping("/realtimeMonitor")
    @IgnoreAuth
    @OperationLog(value = "实时监控")
    public R realtimeMonitor() {
        return R.ok().put("data", analyticsService.getRealtimeMonitor());
    }

    /**
     * 商品销售排行榜
     */
    @RequestMapping("/salesRanking")
    @IgnoreAuth
    @OperationLog(value = "获取销售排行榜")
    public R salesRanking(@RequestParam(required = false) String period,
                          @RequestParam(defaultValue = "10") int limit) {
        return R.ok().put("data", analyticsService.getSalesRanking(period, limit));
    }
}
