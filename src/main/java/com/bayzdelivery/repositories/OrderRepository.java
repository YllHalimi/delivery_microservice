package com.bayzdelivery.repositories;

import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.enums.OrderStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;
import java.util.Optional;

@RestResource(exported = false)
public interface OrderRepository extends CrudRepository<Order, Long> {

    List<Order> findOrdersByOrderStatus(OrderStatus orderStatus);


}
