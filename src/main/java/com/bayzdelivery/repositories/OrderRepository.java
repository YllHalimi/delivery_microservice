package com.bayzdelivery.repositories;

import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RestResource;

@RestResource(exported = false)
public interface OrderRepository extends CrudRepository<Order, Long> {

    Page<Order> findAll(Pageable pageable);

    Page<Order> findOrdersByOrderStatus(OrderStatus orderStatus, Pageable pageable);


}
