package com.service;

import java.util.List;
import java.util.Map;

/**
 * 推荐服务
 */
public interface RecommendationService {

    /**
     * "浏览过此商品的人也买了..." — 基于浏览记录的关联推荐
     */
    List<Map<String, Object>> getAlsoBought(Long goodsId, int limit);

    /**
     * 基于用户的协同过滤推荐
     */
    List<Map<String, Object>> getCollaborativeFiltering(Long userId, int limit);
}
