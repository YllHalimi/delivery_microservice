package com.bayzdelivery.service;

import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {

    Order createOrder(Long customerId, String name, Double price);

    Page<Order> getOrdersByStatus(OrderStatus status, Pageable pageable);
}
