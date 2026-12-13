package com.orderflow.repository;

import com.orderflow.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository
    extends JpaRepository<OrderEntity, Long> {
}