package com.orderflow.kafka.consumer;

import com.orderflow.kafka.event.OrderCreatedEvent;
import com.orderflow.service.OrderEventService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {

    private static final Logger log =
        LoggerFactory.getLogger(OrderEventListener.class);

    private final OrderEventService orderEventService;

    public OrderEventListener(
        OrderEventService orderEventService
    ) {
        this.orderEventService = orderEventService;
    }

    @KafkaListener(
        topics = "${orderflow.kafka.topic.orders-created}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(OrderCreatedEvent event) {

        log.info(
            "Event received: eventId={} orderId={}",
            event.eventId(),
            event.orderId()
        );

        orderEventService.process(event);
    }
}