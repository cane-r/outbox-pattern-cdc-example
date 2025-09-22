package com.example.payments.repositories;

import com.example.payments.entities.Payment;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    public Optional<Payment> findByOrderId(Long orderId);
}
