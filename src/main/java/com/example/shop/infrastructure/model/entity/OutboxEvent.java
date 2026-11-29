package com.example.shop.infrastructure.model.entity;

import com.example.shop.common.model.entity.BaseAuditableEntity;
import com.example.shop.infrastructure.model.enumeration.OutboxStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEvent extends BaseAuditableEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private Long aggregateId;

    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    private String messageKey;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OutboxStatus status;

    @Column(nullable = false)
    private Integer retryCount;

    private Instant publishedAt;

    private Instant nextRetryAt;

    @Column(columnDefinition = "TEXT")
    private String lastError;
}