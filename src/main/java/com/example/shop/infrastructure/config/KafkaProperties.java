package com.example.shop.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.kafka")
public record KafkaProperties(
        Topics topics,
        Consumer consumer
) {
    public record Topics(String orders) {}

    public record Consumer(String groupId) {}
}