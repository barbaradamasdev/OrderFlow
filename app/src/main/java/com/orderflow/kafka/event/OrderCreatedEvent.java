package com.orderflow.kafka.event;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreatedEvent(
    UUID eventId,
    Long orderId,
    Long customerCode,
    BigDecimal amount
) {}