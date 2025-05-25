package com.bayzdelivery.service;

import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    Order createOrder(Long customerId, String name, Double price);

    List<Order> getOrdersByStautus(OrderStatus status);
}
