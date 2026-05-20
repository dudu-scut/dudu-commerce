package com.service.impl;

import com.dao.UserPurchaseRecordDao;
import com.entity.UserPurchaseRecordEntity;
import com.service.UserPurchaseRecordService;
import com.utils.PageUtils;
import com.utils.Query;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;

@Service("userPurchaseRecordService")
public class UserPurchaseRecordServiceImpl extends ServiceImpl<UserPurchaseRecordDao, UserPurchaseRecordEntity> implements UserPurchaseRecordService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<UserPurchaseRecordEntity> page = this.selectPage(
                new Query<UserPurchaseRecordEntity>(params).getPage(),
                new EntityWrapper<UserPurchaseRecordEntity>()
        );
        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPage(Map<String, Object> params, Wrapper<UserPurchaseRecordEntity> wrapper) {
        Page<UserPurchaseRecordEntity> page = new Query<UserPurchaseRecordEntity>(params).getPage();
        page.setRecords(baseMapper.selectPage(page, wrapper));
        return new PageUtils(page);
    }

    @Override
    public List<Map<String, Object>> selectGroupByCategory() {
        return baseMapper.selectGroupByCategory();
    }
}
