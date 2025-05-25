package com.bayzdelivery.controller;

import com.bayzdelivery.exceptions.OrderException;
import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.dto.OrderRequest;
import com.bayzdelivery.model.enums.OrderStatus;
import com.bayzdelivery.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;


    @PostMapping()
    public ResponseEntity<Order> createOrder(@RequestBody OrderRequest request) {
        Order order = orderService.createOrder(
                request.getCustomerId(),
                request.getName(),
                request.getPrice()
        );

        return ResponseEntity.ok(order);
    }

    @GetMapping()
    public ResponseEntity<Page<Order>> getOrdersByStatus(@RequestParam(name = "status") String status, Pageable pageable) {
        OrderStatus orderStatus;
        if (status == null || status.isBlank()) {
            orderStatus = OrderStatus.N_A;
        } else {
            try {
                orderStatus = OrderStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new OrderException("Invalid status value. Must be one of CREATED, ON_PROCESS, DELIVERED, N_A", HttpStatus.BAD_REQUEST);
            }
        }

        Page<Order> orders = orderService.getOrdersByStatus(orderStatus, pageable);
        return ResponseEntity.ok(orders);
    }
}