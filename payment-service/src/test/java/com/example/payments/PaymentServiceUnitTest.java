package com.example.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.payments.entities.OutboxEvent;
import com.example.payments.entities.Payment;
import com.example.payments.models.Payload;
import com.example.payments.repositories.PaymentRepository;
import com.example.payments.service.OutboxService;
import com.example.payments.service.PaymentListener;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceUnitTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentListener paymentListener;

    @Mock
    private OutboxService outboxService;

    @Mock
    private ObjectMapper mapper;

    @Test
    void testPaymentSucceed() {
        Payment payment = new Payment(1L,1L);
        payment.setId(1L);

        Payment payment2 = new Payment(1L,1L);

        when(paymentRepository.saveAndFlush(payment2)).thenReturn(payment);

        Payload payload = new Payload(payment.getId(),payment.getUserId());

        paymentListener.listen(payload);

        assertNotNull(payment.getId());

        verify(paymentRepository, times(1)).saveAndFlush(payment2);

        verifyNoMoreInteractions(paymentRepository);

        ArgumentCaptor<OutboxEvent> argumentCaptor = ArgumentCaptor.forClass(OutboxEvent.class);

        verify(outboxService,times(1)).saveOutboxEvent(argumentCaptor.capture());

        OutboxEvent event = argumentCaptor.getValue();

        assertEquals(event.getEventType(), "PaymentCreated");

        assertEquals(event.getAggregateId(), payment.getOrderId().toString());

        verifyNoMoreInteractions(outboxService);
    }

    @Test
    void testPaymentFailed() {
        Payment payment = new Payment(1L,1L);

        Payment payment2 = new Payment(1L,1L);

        lenient().when(paymentRepository.saveAndFlush(payment2)).thenThrow(new RuntimeException("Test Payment Failed"));

        Payload payload = new Payload(payment.getOrderId(),payment.getUserId());

        paymentListener.listen(payload);

        assertNull(payment.getId());

        ArgumentCaptor<OutboxEvent> argumentCaptor = ArgumentCaptor.forClass(OutboxEvent.class);

        verify(outboxService,times(1)).saveOutboxEvent(argumentCaptor.capture());

        OutboxEvent event = argumentCaptor.getValue();

        assertEquals(event.getEventType(), "PaymentFailed");

        assertEquals(event.getAggregateId(), payment.getOrderId().toString());

        verifyNoMoreInteractions(outboxService);
    }
}
