package com.bayzdelivery.service;

import com.bayzdelivery.exceptions.OrderException;
import com.bayzdelivery.exceptions.PersonException;
import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.enums.OrderStatus;
import com.bayzdelivery.model.enums.PersonType;
import com.bayzdelivery.repositories.OrderRepository;
import com.bayzdelivery.repositories.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger LOG = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PersonRepository personRepository;

    @Override
    @Transactional
    public Order createOrder(Long customerId, String name, Double price) {
        if (customerId == null || price == null || name == null)  {
            throw new OrderException("Invalid values", HttpStatus.BAD_REQUEST);
        }
        Optional<Person> customerOptional = personRepository.findById(customerId);
        if (customerOptional.isEmpty() || customerOptional.get().getPersonType() != PersonType.CUSTOMER) {
            throw new PersonException("Invalid customer", HttpStatus.BAD_REQUEST);
        }

        Order order = new Order();
        order.setName(name);
        order.setPrice(price);
        order.setCustomer(customerOptional.get());
        order.setOrderTime(Instant.now());
        order.setOrderStatus(OrderStatus.CREATED);

        LOG.info("Order created with name {} and price {} by customer id: {}", name, price, customerId);
        return orderRepository.save(order);
    }

    @Override
    public Page<Order> getOrdersByStatus(OrderStatus status, Pageable pageable) {
        Page<Order> orders;
        if (status == OrderStatus.N_A) {
            orders = orderRepository.findAll(pageable);
        } else {
            orders = orderRepository.findOrdersByOrderStatus(status, pageable);
        }
        return orders;
    }
}
