package com.service.impl;

import com.dao.UserBrowseAnalyticsDao;
import com.entity.UserBrowseAnalyticsEntity;
import com.service.UserBrowseAnalyticsService;
import com.utils.PageUtils;
import com.utils.Query;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;

@Service("userBrowseAnalyticsService")
public class UserBrowseAnalyticsServiceImpl extends ServiceImpl<UserBrowseAnalyticsDao, UserBrowseAnalyticsEntity> implements UserBrowseAnalyticsService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<UserBrowseAnalyticsEntity> page = this.selectPage(
                new Query<UserBrowseAnalyticsEntity>(params).getPage(),
                new EntityWrapper<UserBrowseAnalyticsEntity>()
        );
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, Wrapper<UserBrowseAnalyticsEntity> wrapper) {
        Page<UserBrowseAnalyticsEntity> page = new Query<UserBrowseAnalyticsEntity>(params).getPage();
        page.setRecords(baseMapper.selectPage(page, wrapper));
        return new PageUtils(page);
    }

    @Override
    public List<Map<String, Object>> selectGroupByCategory() {
        return baseMapper.selectGroupByCategory();
    }
}
