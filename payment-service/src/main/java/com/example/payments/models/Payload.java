package com.example.payments.models;

public class Payload {
    private Long orderId;
    private Long customerId;
    private String reason;

    public Long getOrderId() {
        return orderId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Payload(Long orderId, Long customerId) {
        this.orderId = orderId;
        this.customerId = customerId;
    }

    public Payload() {
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    @Override
    public String toString() {
        return "Payload [orderId=" + orderId + ", customerId=" + customerId + ", reason=" + reason + ", getOrderId()="
                + getOrderId() + ", getCustomerId()=" + getCustomerId() + ", getReason()=" + getReason() + "]";
    }
}