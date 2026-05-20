package com.service.impl;

import com.dao.AnalyticsDao;
import com.entity.ShangpinxinxiEntity;
import com.service.RecommendationService;
import com.service.ShangpinxinxiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service("recommendationService")
public class RecommendationServiceImpl implements RecommendationService {

    @Autowired
    private AnalyticsDao analyticsDao;

    @Autowired
    private ShangpinxinxiService shangpinxinxiService;

    @Override
    public List<Map<String, Object>> getAlsoBought(Long goodsId, int limit) {
        // 1. 查浏览过该商品的用户
        Map<String, Object> params = new HashMap<>();
        params.put("goodsId", goodsId);
        List<Map<String, Object>> browsers = analyticsDao.selectBrowsedUserIds(params);

        if (browsers == null || browsers.isEmpty()) {
            return getDefaultRecommendations(goodsId, limit);
        }

        List<Long> userIds = new ArrayList<>();
        for (Map<String, Object> row : browsers) {
            Number uid = (Number) row.get("user_id");
            if (uid != null) userIds.add(uid.longValue());
        }

        // 2. 查这些用户买了什么（排除当前商品）
        List<Long> paramUserIds = userIds;
        List<Map<String, Object>> purchases = analyticsDao.selectPurchaseByUserIds(paramUserIds);

        // 3. 聚合统计，按购买次数排序
        Map<Long, Map<String, Object>> goodsMap = new LinkedHashMap<>();
        for (Map<String, Object> row : purchases) {
            Number gid = (Number) row.get("goods_id");
            if (gid == null || gid.longValue() == goodsId) continue;

            Long key = gid.longValue();
            if (!goodsMap.containsKey(key)) {
                Map<String, Object> item = new HashMap<>();
                item.put("goodsId", key);
                item.put("goodsName", row.get("goods_name"));
                item.put("goodsCategory", row.get("goods_category"));
                Number cnt = (Number) row.get("purchase_count");
                item.put("count", cnt != null ? cnt.longValue() : 0);
                goodsMap.put(key, item);
            } else {
                Number cnt = (Number) row.get("purchase_count");
                Map<String, Object> existing = goodsMap.get(key);
                existing.put("count", (Long) existing.get("count") + (cnt != null ? cnt.longValue() : 0));
            }
        }

        // 按购买次数降序排列
        List<Map<String, Object>> result = new ArrayList<>(goodsMap.values());
        result.sort((a, b) -> Long.compare((Long) b.get("count"), (Long) a.get("count")));

        // 截取 limit 并补全商品详情
        List<Map<String, Object>> limited = result.size() > limit ? result.subList(0, limit) : result;
        enrichProductDetails(limited);

        return limited;
    }

    @Override
    public List<Map<String, Object>> getCollaborativeFiltering(Long userId, int limit) {
        // 1. 获取用户-类别偏好矩阵
        List<Map<String, Object>> matrix = analyticsDao.selectUserCategoryMatrix();
        if (matrix == null || matrix.isEmpty()) return new ArrayList<>();

        // 2. 构建用户偏好Map: userId -> {category: score}
        Map<Long, Map<String, Double>> userPrefs = new HashMap<>();
        Set<String> allCategories = new HashSet<>();
        for (Map<String, Object> row : matrix) {
            Number uid = (Number) row.get("user_id");
            if (uid == null) continue;
            String category = (String) row.get("goods_category");
            if (category == null) continue;
            Number score = (Number) row.get("pref_score");

            Long uId = uid.longValue();
            userPrefs.computeIfAbsent(uId, k -> new HashMap<>())
                    .put(category, score != null ? score.doubleValue() : 0);
            allCategories.add(category);
        }

        // 如果目标用户没有偏好数据，返回热门商品
        if (!userPrefs.containsKey(userId)) {
            return getDefaultRecommendations(null, limit);
        }

        // 3. 计算目标用户与其他用户的余弦相似度
        List<String> categoryList = new ArrayList<>(allCategories);
        Map<String, Double> targetPrefs = userPrefs.get(userId);

        // 构建目标用户向量
        double[] targetVec = new double[categoryList.size()];
        for (int i = 0; i < categoryList.size(); i++) {
            targetVec[i] = targetPrefs.getOrDefault(categoryList.get(i), 0.0);
        }

        // 计算目标向量模长
        double targetNorm = 0;
        for (double v : targetVec) targetNorm += v * v;
        targetNorm = Math.sqrt(targetNorm);
        if (targetNorm == 0) return getDefaultRecommendations(null, limit);

        // 计算相似度
        List<Map<String, Object>> similarities = new ArrayList<>();
        for (Map.Entry<Long, Map<String, Double>> entry : userPrefs.entrySet()) {
            Long otherId = entry.getKey();
            if (otherId.equals(userId)) continue;

            Map<String, Double> otherPrefs = entry.getValue();
            double[] otherVec = new double[categoryList.size()];
            for (int i = 0; i < categoryList.size(); i++) {
                otherVec[i] = otherPrefs.getOrDefault(categoryList.get(i), 0.0);
            }

            double dotProduct = 0;
            double otherNorm = 0;
            for (int i = 0; i < categoryList.size(); i++) {
                dotProduct += targetVec[i] * otherVec[i];
                otherNorm += otherVec[i] * otherVec[i];
            }
            otherNorm = Math.sqrt(otherNorm);

            double similarity = otherNorm > 0 ? dotProduct / (targetNorm * otherNorm) : 0;

            if (similarity > 0) {
                Map<String, Object> sim = new HashMap<>();
                sim.put("userId", otherId);
                sim.put("similarity", similarity);
                similarities.add(sim);
            }
        }

        // 按相似度降序排列
        similarities.sort((a, b) -> Double.compare((Double) b.get("similarity"), (Double) a.get("similarity")));
        if (similarities.size() > 10) similarities = similarities.subList(0, 10);

        // 4. 从相似用户的购买记录中提取推荐商品
        List<Long> similarUserIds = new ArrayList<>();
        for (Map<String, Object> sim : similarities) {
            similarUserIds.add(((Number) sim.get("userId")).longValue());
        }

        if (similarUserIds.isEmpty()) return getDefaultRecommendations(null, limit);

        List<Map<String, Object>> purchases = analyticsDao.selectPurchaseByUserIds(similarUserIds);

        // 获取目标用户已购买的商品ID
        Set<Long> purchasedByTarget = new HashSet<>();
        List<Map<String, Object>> targetPurchases = analyticsDao.selectPurchaseByUserIds(Collections.singletonList(userId));
        for (Map<String, Object> row : targetPurchases) {
            Number gid = (Number) row.get("goods_id");
            if (gid != null) purchasedByTarget.add(gid.longValue());
        }

        // 聚合推荐商品（排除已购买的），加权得分
        Map<Long, Map<String, Object>> recommendMap = new LinkedHashMap<>();
        for (Map<String, Object> row : purchases) {
            Number gid = (Number) row.get("goods_id");
            if (gid == null || purchasedByTarget.contains(gid.longValue())) continue;

            Long key = gid.longValue();
            Number uid = (Number) row.get("user_id");
            if (uid == null) continue;

            double weight = 0;
            for (Map<String, Object> sim : similarities) {
                if (((Number) sim.get("userId")).longValue() == uid.longValue()) {
                    weight = (Double) sim.get("similarity");
                    break;
                }
            }

            if (!recommendMap.containsKey(key)) {
                Map<String, Object> item = new HashMap<>();
                item.put("goodsId", key);
                item.put("goodsName", row.get("goods_name"));
                item.put("goodsCategory", row.get("goods_category"));
                item.put("score", weight);
                recommendMap.put(key, item);
            } else {
                Map<String, Object> existing = recommendMap.get(key);
                existing.put("score", (Double) existing.get("score") + weight);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>(recommendMap.values());
        result.sort((a, b) -> Double.compare((Double) b.get("score"), (Double) a.get("score")));

        List<Map<String, Object>> limited = result.size() > limit ? result.subList(0, limit) : result;
        enrichProductDetails(limited);

        return limited;
    }

    /**
     * 默认推荐：按购买次数排序的热门商品
     */
    private List<Map<String, Object>> getDefaultRecommendations(Long excludeGoodsId, int limit) {
        Map<String, Object> params = new HashMap<>();
        params.put("limit", limit + 5);
        List<Map<String, Object>> ranking = analyticsDao.selectSalesRanking(params);
        if (ranking == null) return new ArrayList<>();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : ranking) {
            if (excludeGoodsId != null) {
                Number gid = (Number) row.get("goods_id");
                if (gid != null && gid.longValue() == excludeGoodsId) continue;
            }
            if (result.size() >= limit) break;
            Map<String, Object> item = new HashMap<>();
            item.put("goodsId", row.get("goods_id"));
            item.put("goodsName", row.get("goods_name"));
            item.put("goodsCategory", row.get("goods_category"));
            item.put("count", row.get("total_quantity"));
            result.add(item);
        }
        enrichProductDetails(result);
        return result;
    }

    /**
     * 补全商品详情（价格、图片等）
     */
    private void enrichProductDetails(List<Map<String, Object>> items) {
        for (Map<String, Object> item : items) {
            Number goodsId = (Number) item.get("goodsId");
            if (goodsId != null) {
                ShangpinxinxiEntity product = shangpinxinxiService.selectById(goodsId.longValue());
                if (product != null) {
                    item.put("price", product.getPrice());
                    item.put("picture", product.getTupian());
                    item.put("goodsName", product.getShangpinmingcheng());
                    item.put("goodsCategory", product.getLeibie());
                }
            }
        }
    }
}
