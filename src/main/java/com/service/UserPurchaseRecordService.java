package com.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.entity.UserPurchaseRecordEntity;
import com.utils.PageUtils;

import java.util.List;
import java.util.Map;

/**
 * 用户购买记录
 */
public interface UserPurchaseRecordService extends IService<UserPurchaseRecordEntity> {

    PageUtils queryPage(Map<String, Object> params);

    PageUtils queryPage(Map<String, Object> params, Wrapper<UserPurchaseRecordEntity> wrapper);

    List<Map<String, Object>> selectGroupByCategory();
}
