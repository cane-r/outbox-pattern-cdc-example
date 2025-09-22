package com.example.payments.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.payments.entities.OutboxEvent;
import com.example.payments.entities.Payment;
import com.example.payments.models.Payload;
import com.example.payments.repositories.PaymentRepository;
import com.example.payments.utils.TestUtils;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class PaymentListener {
    private final PaymentRepository paymentRepository;
    private final OutboxService outboxService;
    private final ObjectMapper mapper;

    private final Logger log = LoggerFactory.getLogger(PaymentListener.class);


    public PaymentListener(PaymentRepository paymentRepository,OutboxService outboxService, ObjectMapper mapper) {
        this.paymentRepository = paymentRepository;
        this.outboxService = outboxService;
        this.mapper = mapper;
    }

    @KafkaListener(topics = "OrderCreated")
    @Transactional
    public void listen(Payload payload) {
        // turn those to log.info, error etc
        log.info("Received order event in payment service: " + payload);

        try {
            // disable during tests
            if (!TestUtils.isInTestMode() && !new java.util.Random().nextBoolean()) {
                throw new Exception("For the order with id " + payload.getOrderId()+" could not create payment for this user with id : " + payload.getCustomerId() + " reason : Check credit card!");
            }

            Payment payment = new Payment(payload.getCustomerId(), payload.getOrderId());
            Payment saved = paymentRepository.saveAndFlush(payment);

            log.info("Payment created! ID: " + saved.getId() + " For the order with id " + payload.getOrderId());

            OutboxEvent successEvent = new OutboxEvent();
            successEvent.setAggregateType("Payment");
            successEvent.setAggregateId(payload.getOrderId().toString());
            successEvent.setEventType("PaymentCreated");
            successEvent.setPayload(mapper.writeValueAsString(
                new Payload(payload.getOrderId(), payload.getCustomerId())
            ));

            outboxService.saveOutboxEvent(successEvent);

        } catch (Exception ex) {
            log.error("Payment failed For the order with id " + payload.getOrderId() + ", error message : " + ex.getMessage(),ex);
            try {
                OutboxEvent failureEvent = new OutboxEvent();
                failureEvent.setAggregateType("Payment");
                failureEvent.setAggregateId(payload.getOrderId().toString());
                failureEvent.setEventType("PaymentFailed");

                Payload failedPayload = new Payload(payload.getOrderId(), payload.getCustomerId());
                failedPayload.setReason(ex.getMessage());

                failureEvent.setPayload(mapper.writeValueAsString(failedPayload));

                outboxService.saveOutboxEvent(failureEvent);

            } catch (Exception outboxException) {
                log.error("Critical: failed to persist PaymentFailed event for order "
                        + payload.getOrderId() + " : " + outboxException.getMessage(),outboxException);
            }
        }
    }   
}