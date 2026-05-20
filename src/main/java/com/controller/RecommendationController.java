package com.controller;

import com.annotation.IgnoreAuth;
import com.annotation.OperationLog;
import com.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.utils.R;

/**
 * 推荐系统
 */
@RestController
@RequestMapping("/recommendation")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    /**
     * "浏览过此商品的人也买了..." — 关联推荐
     */
    @IgnoreAuth
    @RequestMapping("/alsoBought/{goodsId}")
    @OperationLog(value = "获取关联推荐")
    public R alsoBought(@PathVariable("goodsId") Long goodsId,
                        @RequestParam(defaultValue = "6") int limit) {
        return R.ok().put("data", recommendationService.getAlsoBought(goodsId, limit));
    }

    /**
     * 协同过滤推荐（基于用户）
     */
    @IgnoreAuth
    @RequestMapping("/collaborative/{userId}")
    @OperationLog(value = "获取协同过滤推荐")
    public R collaborative(@PathVariable("userId") Long userId,
                           @RequestParam(defaultValue = "6") int limit) {
        return R.ok().put("data", recommendationService.getCollaborativeFiltering(userId, limit));
    }
}
