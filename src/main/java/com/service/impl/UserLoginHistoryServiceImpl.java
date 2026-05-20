package com.service.impl;

import com.dao.UserLoginHistoryDao;
import com.entity.UserLoginHistoryEntity;
import com.service.UserLoginHistoryService;
import com.utils.PageUtils;
import com.utils.Query;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;

@Service("userLoginHistoryService")
public class UserLoginHistoryServiceImpl extends ServiceImpl<UserLoginHistoryDao, UserLoginHistoryEntity> implements UserLoginHistoryService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<UserLoginHistoryEntity> page = this.selectPage(
                new Query<UserLoginHistoryEntity>(params).getPage(),
                new EntityWrapper<UserLoginHistoryEntity>()
        );
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, Wrapper<UserLoginHistoryEntity> wrapper) {
        Page<UserLoginHistoryEntity> page = new Query<UserLoginHistoryEntity>(params).getPage();
        page.setRecords(baseMapper.selectPage(page, wrapper));
        return new PageUtils(page);
    }

    @Override
    public List<Map<String, Object>> selectGroupByDate(Map<String, Object> params) {
        return baseMapper.selectGroupByDate(params);
    }
}
