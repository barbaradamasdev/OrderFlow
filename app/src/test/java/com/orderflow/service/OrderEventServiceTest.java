package com.orderflow.service;

import com.orderflow.config.TestcontainersConfiguration;
import com.orderflow.kafka.event.OrderCreatedEvent;
import com.orderflow.repository.OrderRepository;
import com.orderflow.repository.ProcessedEventRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.UUID;

import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.kafka.listener.auto-startup=false"
})
@Import(TestcontainersConfiguration.class)
class OrderEventServiceTest {

    @Autowired
    private OrderEventService service;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProcessedEventRepository processedEventRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        processedEventRepository.deleteAll();
    }

    private OrderCreatedEvent createEvent(BigDecimal amount) {
        return new OrderCreatedEvent(
            UUID.randomUUID(),
            1001L,
            501L,
            amount
        );
    }

    @Test
    void shouldPersistOrderAndProcessedEvent() {

        var event = createEvent(new BigDecimal("150.00"));

        service.process(event);

        assertThat(orderRepository.existsById(event.orderId()))
            .isTrue();

        assertThat(processedEventRepository.existsById(event.eventId()))
            .isTrue();
    }

    @Test
    void shouldIgnoreDuplicateEvent() {

        var event = createEvent(new BigDecimal("150.00"));

        service.process(event);
        service.process(event);

        assertThat(orderRepository.count()).isEqualTo(1);
        assertThat(processedEventRepository.count()).isEqualTo(1);
    }

    @Test
    void shouldRollbackWhenOrderIsInvalid() {

        var event = createEvent(new BigDecimal("-150.00"));

        assertThatThrownBy(() -> service.process(event))
            .isInstanceOf(RuntimeException.class);

        assertThat(orderRepository.existsById(event.orderId()))
            .isFalse();

        assertThat(processedEventRepository.existsById(event.eventId()))
            .isFalse();
    }

    @Test
    void shouldProcessConcurrentDuplicateEventsOnlyOnce()
        throws Exception {

    var event = createEvent(new BigDecimal("150.00"));

    var latch = new CountDownLatch(1);

    try (var executor = Executors.newFixedThreadPool(2)) {

        var first = executor.submit(() -> {
            latch.await();
            service.process(event);
            return null;
        });

        var second = executor.submit(() -> {
            latch.await();
            service.process(event);
            return null;
        });

        latch.countDown();

        first.get(30, TimeUnit.SECONDS);
        second.get(30, TimeUnit.SECONDS);
    }

    assertThat(orderRepository.count()).isEqualTo(1);
    assertThat(processedEventRepository.count()).isEqualTo(1);
}
}