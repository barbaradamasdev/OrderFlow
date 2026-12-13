package com.orderflow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.orderflow.config.TestcontainersConfiguration;

@SpringBootTest(properties = {
    "spring.kafka.listener.auto-startup=false"
})
@Import(TestcontainersConfiguration.class)
class OrderFlowApplicationTest {

    @Test
    void contextLoads() {
    }
}