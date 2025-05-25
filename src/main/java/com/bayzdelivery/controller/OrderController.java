package com.bayzdelivery.controller;

import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.dto.OrderRequest;
import com.bayzdelivery.model.enums.OrderStatus;
import com.bayzdelivery.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;


    @PostMapping("/api/orders")
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request) {
        Order order = orderService.createOrder(
                request.getCustomerId(),
                request.getName(),
                request.getPrice()
        );
        return ResponseEntity.ok(order);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getOrdersByStatus(@RequestParam(required = false) OrderStatus status) {
        List<Order> orders = orderService.getOrdersByStautus(status);
        return ResponseEntity.ok(orders);
    }
}