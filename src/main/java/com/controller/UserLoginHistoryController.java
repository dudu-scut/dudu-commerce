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
import com.entity.UserLoginHistoryEntity;
import com.service.UserLoginHistoryService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.MPUtil;

/**
 * 用户登录历史
 */
@RestController
@RequestMapping("/userLoginHistory")
public class UserLoginHistoryController {

    @Autowired
    private UserLoginHistoryService userLoginHistoryService;

    /**
     * 分页列表
     */
    @RequestMapping("/page")
    @OperationLog(value = "获取登录历史分页列表")
    public R page(@RequestParam Map<String, Object> params, UserLoginHistoryEntity entity, HttpServletRequest request) {
        EntityWrapper<UserLoginHistoryEntity> ew = new EntityWrapper<UserLoginHistoryEntity>();
        PageUtils page = userLoginHistoryService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, entity), params), params));
        return R.ok().put("data", page);
    }

    /**
     * 列表
     */
    @RequestMapping("/list")
    @OperationLog(value = "获取登录历史列表")
    public R list(UserLoginHistoryEntity entity) {
        EntityWrapper<UserLoginHistoryEntity> ew = new EntityWrapper<UserLoginHistoryEntity>();
        ew.allEq(MPUtil.allEQMapPre(entity, "userLoginHistory"));
        return R.ok().put("data", userLoginHistoryService.selectList(ew));
    }

    /**
     * 详情
     */
    @RequestMapping("/info/{id}")
    @OperationLog(value = "获取登录历史详情")
    public R info(@PathVariable("id") Long id) {
        UserLoginHistoryEntity entity = userLoginHistoryService.selectById(id);
        return R.ok().put("data", entity);
    }

    /**
     * 按日期分组统计
     */
    @RequestMapping("/groupByDate")
    @OperationLog(value = "登录历史按日期统计")
    public R groupByDate(@RequestParam Map<String, Object> params) {
        return R.ok().put("data", userLoginHistoryService.selectGroupByDate(params));
    }

    /**
     * 删除
     */
    @RequestMapping("/delete")
    @OperationLog(value = "删除登录历史")
    public R delete(@RequestBody Long[] ids) {
        userLoginHistoryService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
}
