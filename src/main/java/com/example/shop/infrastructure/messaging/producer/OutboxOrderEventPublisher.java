package com.example.shop.infrastructure.messaging.producer;

import com.example.shop.infrastructure.model.entity.OutboxEvent;
import com.example.shop.infrastructure.model.enumeration.OutboxStatus;
import com.example.shop.infrastructure.repository.OutboxEventRepository;
import com.example.shop.order.exception.OrderPublishException;
import com.example.shop.order.model.dto.OrderCreatedEvent;
import com.example.shop.order.port.OrderEventPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Component
public class OutboxOrderEventPublisher implements OrderEventPublisher {

    private static final String ORDER_CREATED_EVENT_TYPE = "ORDER_CREATED";

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final String ordersTopic;

    public OutboxOrderEventPublisher(
            OutboxEventRepository outboxEventRepository,
            ObjectMapper objectMapper,
            @Value("${app.kafka.topics.orders}") String ordersTopic) {
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
        this.ordersTopic = ordersTopic;
    }

    @Override
    public void publishOrderCreated(OrderCreatedEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .id(UUID.randomUUID())
                    .aggregateId(event.orderId())
                    .eventType(ORDER_CREATED_EVENT_TYPE)
                    .topic(ordersTopic)
                    .messageKey(String.valueOf(event.orderId()))
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .retryCount(0)
                    .build();

            outboxEventRepository.save(outboxEvent);
        } catch (Exception e) {
            throw new OrderPublishException(
                    "Could not create outbox event for order: " + event.orderId(),
                    e
            );
        }
    }
}
