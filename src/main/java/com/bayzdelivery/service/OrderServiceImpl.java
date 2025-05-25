package com.bayzdelivery.service;

import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.enums.OrderStatus;
import com.bayzdelivery.model.enums.PersonType;
import com.bayzdelivery.repositories.OrderRepository;
import com.bayzdelivery.repositories.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PersonRepository personRepository;

    @Override
    @Transactional
    public Order createOrder(Long customerId, String name, Double price) {
        if (customerId == null || price == null) {
            throw new IllegalArgumentException("Invalid values");
        }
        Optional<Person> customerOptional = personRepository.findById(customerId);
        if (customerOptional.isEmpty() || customerOptional.get().getPersonType() != PersonType.CUSTOMER) {
            throw new IllegalArgumentException("Invalid customer");
        }

        Order order = new Order();
        order.setName(name);
        order.setPrice(price);
        order.setCustomer(customerOptional.get());
        order.setOrderTime(Instant.now());
        order.setOrderStatus(OrderStatus.CREATED);

        return orderRepository.save(order);
    }

    @Override
    public List<Order> getOrdersByStautus(OrderStatus status) {
        List<Order> orders;
        if (status == OrderStatus.N_A) {
            orders = (List<Order>) orderRepository.findAll();
        } else {
            orders = orderRepository.findOrdersByOrderStatus(status);
        }
        return orders;
    }
}
