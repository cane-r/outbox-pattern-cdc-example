package com.example.orders.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.orders.entities.Order;

@Repository
public interface ProductRepository extends JpaRepository<Order, Long> {}
