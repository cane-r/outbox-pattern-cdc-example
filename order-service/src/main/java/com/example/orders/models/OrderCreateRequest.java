package com.example.orders.models;

public class OrderCreateRequest {
    private final Long userId; 
    private final String productId;

    public OrderCreateRequest(Long userId, String productId) {
        this.userId = userId;
        this.productId = productId;
    }
    public Long getUserId() {
        return userId;
    }
    public String getProductId() {
        return productId;
    } 

}
