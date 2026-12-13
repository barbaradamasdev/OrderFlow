package com.orderflow.service;

import com.orderflow.entity.OrderEntity;
import com.orderflow.kafka.event.OrderCreatedEvent;
import com.orderflow.repository.ProcessedEventRepository;

import jakarta.persistence.EntityManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderEventService {

    private static final Logger log =
        LoggerFactory.getLogger(OrderEventService.class);

    private final ProcessedEventRepository processedEventRepository;
    private final EntityManager entityManager;

    public OrderEventService(
        ProcessedEventRepository processedEventRepository,
        EntityManager entityManager
    ) {
        this.processedEventRepository = processedEventRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public void process(OrderCreatedEvent event) {

        int inserted = processedEventRepository
            .insertIfNotExists(event.eventId());

        if (inserted == 0) {
            log.info(
                "Duplicate event ignored: eventId={}",
                event.eventId()
            );
            return;
        }

        OrderEntity order = new OrderEntity(
            event.orderId(),
            event.customerCode(),
            event.amount()
        );

        entityManager.persist(order);

        log.info(
            "Order processed: eventId={} orderId={}",
            event.eventId(),
            event.orderId()
        );
    }
}