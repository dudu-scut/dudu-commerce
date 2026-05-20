package com.event;

import com.entity.OrdersEntity;
import org.springframework.context.ApplicationEvent;

/**
 * 下单事件
 */
public class OrderPlacedEvent extends ApplicationEvent {

    private final OrdersEntity order;

    public OrderPlacedEvent(Object source, OrdersEntity order) {
        super(source);
        this.order = order;
    }

    public OrdersEntity getOrder() {
        return order;
    }
}
