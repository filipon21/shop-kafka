package com.example.shop.order.port;

import com.example.shop.order.model.dto.OrderCreatedEvent;

public interface OrderEventPublisher {

    void publishOrderCreated(OrderCreatedEvent event);
}
