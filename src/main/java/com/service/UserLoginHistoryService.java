package com.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.entity.UserLoginHistoryEntity;
import com.utils.PageUtils;

import java.util.List;
import java.util.Map;

/**
 * 用户登录历史
 */
public interface UserLoginHistoryService extends IService<UserLoginHistoryEntity> {

    PageUtils queryPage(Map<String, Object> params);

    PageUtils queryPage(Map<String, Object> params, Wrapper<UserLoginHistoryEntity> wrapper);

    List<Map<String, Object>> selectGroupByDate(Map<String, Object> params);
}
