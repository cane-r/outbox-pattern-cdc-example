package com.example.orders.service;

import com.example.orders.entities.Order;
import com.example.orders.entities.OutboxEvent;
import com.example.orders.models.InvalidJsonException;
import com.example.orders.models.Payload;
import com.example.orders.repositories.OrderRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OutboxService outboxService;
    private ObjectMapper mapper;

    private final Logger log = LoggerFactory.getLogger(OrderService.class);


    public OrderService(OrderRepository orderRepository, OutboxService outboxService, ObjectMapper mapper) {
        this.orderRepository = orderRepository;
        this.outboxService = outboxService;
        this.mapper = mapper;
    }

    @Transactional
    public Long createOrder(Long userId, String productId) {
        Order order = new Order(userId, productId);
        Order order2 = orderRepository.save(order);
        Long orderId = order2.getId();

        log.info("Order created for the user with id : " + userId + " , order id is : " + orderId);

        OutboxEvent e = new OutboxEvent();
        e.setAggregateType("Order");
        e.setAggregateId(orderId.toString());
        e.setEventType("OrderCreated");

        try {
            e.setPayload(mapper.writeValueAsString(new Payload(orderId, userId)));
        } catch (JsonProcessingException ex) {
            throw new InvalidJsonException("Failed to serialize payload for OrderCreated event", ex);
        }
        outboxService.saveOutboxEvent(e);

        return orderId;
    }
}
