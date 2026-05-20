package com.dao;

import com.entity.UserBrowseAnalyticsEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;

/**
 * 用户浏览分析记录
 */
public interface UserBrowseAnalyticsDao extends BaseMapper<UserBrowseAnalyticsEntity> {

    List<Map<String, Object>> selectGroupByCategory();
}
