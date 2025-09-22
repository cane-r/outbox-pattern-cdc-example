package com.example.orders.controller;

import com.example.orders.models.OrderCreateRequest;
import com.example.orders.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders/")
public class OrderController {
    private final OrderService orderService;
    public OrderController(OrderService orderService) { this.orderService = orderService; }

    @PostMapping
    public ResponseEntity<String> create(@RequestBody OrderCreateRequest req) {
        Long id = orderService.createOrder(req.getUserId(), req.getProductId());
        return ResponseEntity.ok("created : " + id);
    }
}