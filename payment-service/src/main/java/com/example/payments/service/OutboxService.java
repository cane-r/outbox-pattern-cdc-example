package com.example.payments.service;

import org.springframework.dao.DataAccessException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.payments.entities.OutboxEvent;
import com.example.payments.repositories.OutboxRepository;

@Service
public class OutboxService {
    private final OutboxRepository outboxRepository;

    public OutboxService(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    // retry outbox events
    @Retryable(
        value = { DataAccessException.class },
        maxAttempts = 3,
        backoff = @Backoff(delay = 200)
    )
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveOutboxEvent(OutboxEvent event) {
        // if(new Random().nextInt(50) < 2) {
        //     throw new RuntimeException("Outbox save failed for the event" + event.getAggregateId() + " , retrying ...");
        // }
        outboxRepository.save(event);
        //System.out.println("Outbox event created for the order : " +event.getAggregateId() + " outbox id : " + event.getId());
    }

    @Recover
    public void recoverOutboxEvent(DataAccessException e, OutboxEvent event) {
        // handle retry exhausted
    }
}