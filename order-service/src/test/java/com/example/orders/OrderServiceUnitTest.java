package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.orders.entities.Order;
import com.example.orders.entities.OrderStatus;
import com.example.orders.entities.OutboxEvent;
import com.example.orders.models.OrderCreateRequest;
import com.example.orders.models.Payload;
import com.example.orders.repositories.OrderRepository;
import com.example.orders.service.OrderListener;
import com.example.orders.service.OrderService;
import com.example.orders.service.OutboxService;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
public class OrderServiceUnitTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderListener orderListener;

    @Mock
    private OutboxService outboxService;

    @Mock
    private ObjectMapper mapper;

    @InjectMocks
    private OrderService orderService;

    @Test
    void testOrderCreatedPaymentSucceed() {
        Order order = new Order(1L,"1");

        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        //doReturn(Optional.of(order)).when(orderRepository).findById(order.getId());

        Payload payload = new Payload(order.getId(),order.getUserId());

        orderListener.listenOrderSuccess(payload);

        assertEquals(order.getOrderStatus() , OrderStatus.PAID);

        verify(orderRepository, times(1)).saveAndFlush(order);

        verifyNoMoreInteractions(orderRepository);
    }

    @Test
    void testOrderCreatedAndOutboxEventCreated() throws Exception {
        OrderCreateRequest orderCreateRequest = new OrderCreateRequest(1L, "1L");
        Order order = new Order(orderCreateRequest.getUserId(),orderCreateRequest.getProductId());
        order.setId(1L);

        String payloadString = "{\"orderId\":1,\"customerId\":1,\"reason\":null}";

        when(orderRepository.save(any(Order.class))).thenReturn(order);

        lenient().when(mapper.writeValueAsString(any(Payload.class)))
                .thenReturn(payloadString);

        Long orderId = orderService.createOrder(orderCreateRequest.getUserId(), orderCreateRequest.getProductId());

        assertEquals(1L, orderId);   

        ArgumentCaptor<OutboxEvent> argumentCaptor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxService,times(1)).saveOutboxEvent(argumentCaptor.capture());

        OutboxEvent event = argumentCaptor.getValue();

        assertEquals(event.getAggregateId(), orderId.toString());

        assertEquals(event.getPayload(), payloadString);
    }

    @Test
    void testOrderCreatedAndOutboxEventFailed() throws Exception {
        OrderCreateRequest orderCreateRequest = new OrderCreateRequest(1L, "1L");
        Order order = new Order(orderCreateRequest.getUserId(),orderCreateRequest.getProductId());
        order.setId(1L);

        String payloadString = "{\"orderId\":1,\"customerId\":1,\"reason\":null}";

        when(orderRepository.save(any(Order.class))).thenThrow((new RuntimeException("Order Create Failed")));

        lenient().when(mapper.writeValueAsString(any(Payload.class)))
                .thenReturn(payloadString);

        assertThrows(RuntimeException.class, () -> orderService.createOrder(orderCreateRequest.getUserId(), orderCreateRequest.getProductId()));

        ArgumentCaptor<OutboxEvent> argumentCaptor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxService,times(0)).saveOutboxEvent(argumentCaptor.capture());
    }
}
