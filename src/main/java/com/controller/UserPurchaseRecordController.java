package com.controller;

import java.util.Arrays;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

import com.annotation.OperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.UserPurchaseRecordEntity;
import com.service.UserPurchaseRecordService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.MPUtil;

/**
 * 用户购买记录
 */
@RestController
@RequestMapping("/userPurchaseRecord")
public class UserPurchaseRecordController {

    @Autowired
    private UserPurchaseRecordService userPurchaseRecordService;

    /**
     * 分页列表
     */
    @RequestMapping("/page")
    @OperationLog(value = "获取购买记录分页列表")
    public R page(@RequestParam Map<String, Object> params, UserPurchaseRecordEntity entity, HttpServletRequest request) {
        EntityWrapper<UserPurchaseRecordEntity> ew = new EntityWrapper<UserPurchaseRecordEntity>();
        PageUtils page = userPurchaseRecordService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/list")
    @OperationLog(value = "获取购买记录列表")
    public R list(UserPurchaseRecordEntity entity) {
        EntityWrapper<UserPurchaseRecordEntity> ew = new EntityWrapper<UserPurchaseRecordEntity>();
        ew.allEq(MPUtil.allEQMapPre(entity, "userPurchaseRecord"));
        return R.ok().put("data", userPurchaseRecordService.selectList(ew));
    }

    /**
     * 详情
     */
    @RequestMapping("/info/{id}")
    @OperationLog(value = "获取购买记录详情")
    public R info(@PathVariable("id") Long id) {
        UserPurchaseRecordEntity entity = userPurchaseRecordService.selectById(id);
        return R.ok().put("data", entity);
    }

    /**
     * 按类别分组统计
     */
    @RequestMapping("/groupByCategory")
    @OperationLog(value = "购买记录按类别统计")
    public R groupByCategory() {
        return R.ok().put("data", userPurchaseRecordService.selectGroupByCategory());
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @OperationLog(value = "删除购买记录")
    public R delete(@RequestBody Long[] ids) {
        userPurchaseRecordService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
}
