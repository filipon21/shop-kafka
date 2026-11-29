package com.example.shop.infrastructure.model.enumeration;

public enum OutboxStatus {
    PENDING,
    PROCESSING,
    PUBLISHED,
    FAILED
}