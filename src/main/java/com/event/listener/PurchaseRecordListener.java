package com.event.listener;

import com.entity.OrdersEntity;
import com.entity.ShangpinxinxiEntity;
import com.entity.UserPurchaseRecordEntity;
import com.event.OrderPlacedEvent;
import com.service.ShangpinxinxiService;
import com.service.UserPurchaseRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 购买记录监听器 - 下单后自动采集购买记录
 */
@Component
public class PurchaseRecordListener {

    @Autowired
    private UserPurchaseRecordService userPurchaseRecordService;

    @Autowired
    private ShangpinxinxiService shangpinxinxiService;

    @EventListener
    public void handleOrderPlaced(OrderPlacedEvent event) {
        OrdersEntity order = event.getOrder();
        if (order == null) {
            return;
        }

        // 查询商品类别
        String goodsCategory = null;
        if (order.getGoodid() != null) {
            ShangpinxinxiEntity product = shangpinxinxiService.selectById(order.getGoodid());
            if (product != null) {
                goodsCategory = product.getLeibie();
            }
        }

        // 组装购买记录
        UserPurchaseRecordEntity record = new UserPurchaseRecordEntity();
        record.setUserId(order.getUserid());
        record.setGoodsId(order.getGoodid());
        record.setGoodsCategory(goodsCategory);
        record.setGoodsName(order.getGoodname());
        record.setUnitPrice(order.getPrice());
        record.setQuantity(order.getBuynumber());
        record.setTotalAmount(order.getTotal());
        record.setOrderId(order.getOrderid());
        record.setPurchaseTime(new Date());

        userPurchaseRecordService.insert(record);
    }
}
