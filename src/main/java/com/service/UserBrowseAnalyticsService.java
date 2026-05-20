package com.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.entity.UserBrowseAnalyticsEntity;
import com.utils.PageUtils;

import java.util.List;
import java.util.Map;

/**
 * 用户浏览分析记录
 */
public interface UserBrowseAnalyticsService extends IService<UserBrowseAnalyticsEntity> {

    PageUtils queryPage(Map<String, Object> params);

    PageUtils queryPage(Map<String, Object> params, Wrapper<UserBrowseAnalyticsEntity> wrapper);

    List<Map<String, Object>> selectGroupByCategory();
}
