package com.example.orders.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.orders.entities.Order;
import com.example.orders.entities.OrderStatus;
import com.example.orders.models.Payload;
import com.example.orders.repositories.OrderRepository;

@Component
@Transactional
public class OrderListener {
  private final OrderRepository orderRepository;

  private static final Logger log = LoggerFactory.getLogger(OrderListener.class);


  public OrderListener(OrderRepository orderRepository) {
    this.orderRepository = orderRepository;
  }

 @KafkaListener(topics = "PaymentCreated")
    public void listenOrderSuccess(Payload payload) {
        log.info("Received payment event in order service: " + payload);

        try {
            Order order = orderRepository.findById(payload.getOrderId()).orElseThrow(()-> new RuntimeException("Order not found with id : " + payload.getOrderId()));
            order.setOrderStatus(OrderStatus.PAID);
            orderRepository.saveAndFlush(order);
            log.info("Order with id " + payload.getOrderId() + " is set to PAID status");
          }
        catch (Exception e){
          log.error(e.getMessage(),e);
          throw new RuntimeException(e);
        }
      }
    
    @KafkaListener(topics = "PaymentFailed")
    public void listenOrderFailure(Payload payload) {
       log.info("Received payment event in order service: " + payload);

       try {
           Order order = orderRepository.findById(payload.getOrderId()).orElseThrow(()-> new RuntimeException("Order not found with id : " + payload.getOrderId()));
           order.setOrderStatus(OrderStatus.FAILED);
           orderRepository.saveAndFlush(order);
           System.out.println("Order with id " + payload.getOrderId() + " is set to FAILED status , reason :" + payload.getReason());
         }
       catch (Exception e){
         log.error(e.getMessage(),e);
         throw new RuntimeException(e);
       }
    }
}