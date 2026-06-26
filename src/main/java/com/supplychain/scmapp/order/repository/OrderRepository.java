package com.supplychain.scmapp.order.repository;

import com.supplychain.scmapp.order.model.Order;
import com.supplychain.scmapp.order.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    Page<Order> findByCustomerEmailContainingIgnoreCase(String email, Pageable pageable);

    boolean existsByOrderNumber(String orderNumber);
}