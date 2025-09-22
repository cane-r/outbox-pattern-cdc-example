package com.example.payments.repositories;

import com.example.payments.entities.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.UUID;

public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {
    @Query("SELECT o FROM OutboxEvent o ORDER BY o.createdAt ASC")
    List<OutboxEvent> findUnprocessed();
    default void markProcessed(UUID id) { deleteById(id); }
}
