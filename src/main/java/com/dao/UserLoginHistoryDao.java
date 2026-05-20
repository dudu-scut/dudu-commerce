package com.dao;

import com.entity.UserLoginHistoryEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;

/**
 * 用户登录历史
 */
public interface UserLoginHistoryDao extends BaseMapper<UserLoginHistoryEntity> {

    List<Map<String, Object>> selectGroupByDate(Map<String, Object> params);
}
