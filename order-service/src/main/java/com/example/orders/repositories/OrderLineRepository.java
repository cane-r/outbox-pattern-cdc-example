
package com.example.orders.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.orders.entities.OrderLine;

@Repository
public interface OrderLineRepository extends JpaRepository<OrderLine, Long> {}
