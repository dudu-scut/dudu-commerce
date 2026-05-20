package com.controller;

import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

import com.annotation.OperationLog;
import com.entity.ShangpinxinxiEntity;
import com.service.ShangpinxinxiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.UserBrowseAnalyticsEntity;
import com.service.UserBrowseAnalyticsService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.MPUtil;

/**
 * 用户浏览分析记录
 */
@RestController
@RequestMapping("/userBrowseAnalytics")
public class UserBrowseAnalyticsController {

    @Autowired
    private UserBrowseAnalyticsService userBrowseAnalyticsService;

    @Autowired
    private ShangpinxinxiService shangpinxinxiService;

    /**
     * 前端保存（浏览上报）
     */
    @RequestMapping("/save")
    @OperationLog(value = "保存浏览记录")
    public R save(@RequestBody UserBrowseAnalyticsEntity entity, HttpServletRequest request) {
        // 根据商品ID回填类别信息
        if (entity.getGoodsId() != null) {
            ShangpinxinxiEntity product = shangpinxinxiService.selectById(entity.getGoodsId());
            if (product != null) {
                entity.setGoodsCategory(product.getLeibie());
            }
        }
        entity.setBrowseTime(new Date());
        userBrowseAnalyticsService.insert(entity);
        return R.ok();
    }

    /**
     * 分页列表
     */
    @RequestMapping("/page")
    @OperationLog(value = "获取浏览分析分页列表")
    public R page(@RequestParam Map<String, Object> params, UserBrowseAnalyticsEntity entity, HttpServletRequest request) {
        EntityWrapper<UserBrowseAnalyticsEntity> ew = new EntityWrapper<UserBrowseAnalyticsEntity>();
        PageUtils page = userBrowseAnalyticsService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/list")
    @OperationLog(value = "获取浏览分析列表")
    public R list(UserBrowseAnalyticsEntity entity) {
        EntityWrapper<UserBrowseAnalyticsEntity> ew = new EntityWrapper<UserBrowseAnalyticsEntity>();
        ew.allEq(MPUtil.allEQMapPre(entity, "userBrowseAnalytics"));
        return R.ok().put("data", userBrowseAnalyticsService.selectList(ew));
    }

    /**
     * 详情
     */
    @RequestMapping("/info/{id}")
    @OperationLog(value = "获取浏览分析详情")
    public R info(@PathVariable("id") Long id) {
        UserBrowseAnalyticsEntity entity = userBrowseAnalyticsService.selectById(id);
        return R.ok().put("data", entity);
    }

    /**
     * 按类别分组统计
     */
    @RequestMapping("/groupByCategory")
    @OperationLog(value = "浏览分析按类别统计")
    public R groupByCategory() {
        return R.ok().put("data", userBrowseAnalyticsService.selectGroupByCategory());
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @OperationLog(value = "删除浏览分析记录")
    public R delete(@RequestBody Long[] ids) {
        userBrowseAnalyticsService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
}
