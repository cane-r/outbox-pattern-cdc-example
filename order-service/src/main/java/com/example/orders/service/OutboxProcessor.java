package com.example.orders.service;

import com.example.orders.entities.OutboxEvent;
import com.example.orders.repositories.OutboxRepository;
import org.springframework.kafka.core.KafkaTemplate;
import java.util.List;

//@Component
public class OutboxProcessor {
    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    public OutboxProcessor(OutboxRepository outboxRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
    }
    public void processOutbox() {
        List<OutboxEvent> events = outboxRepository.findUnprocessed();
        for (OutboxEvent e : events) {
            String topic = switch (e.getEventType()) {
                case "OrderCreated" -> "order.events";
                case "OrderFailed" -> "order.failed";
                default -> "order.unknown";
            };
            kafkaTemplate.send(topic, e.getAggregateId(), e.getPayload());
            outboxRepository.markProcessed(e.getId());
        }
    }
}
