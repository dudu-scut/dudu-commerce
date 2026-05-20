package com.dao;

import com.entity.UserPurchaseRecordEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;

/**
 * 用户购买记录
 */
public interface UserPurchaseRecordDao extends BaseMapper<UserPurchaseRecordEntity> {

    List<Map<String, Object>> selectGroupByCategory();
}
