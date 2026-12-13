package com.orderflow.repository;

import com.orderflow.entity.ProcessedEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ProcessedEventRepository
    extends JpaRepository<ProcessedEventEntity, UUID> {

    @Modifying
    @Query(value = """
        INSERT INTO processed_events (event_id)
        VALUES (:eventId)
        ON CONFLICT (event_id) DO NOTHING
        """, nativeQuery = true)
    int insertIfNotExists(@Param("eventId") UUID eventId);
}