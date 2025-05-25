package com.bayzdelivery.service;

import com.bayzdelivery.exceptions.DeliveryException;
import com.bayzdelivery.exceptions.GlobalExceptionHandler;
import com.bayzdelivery.exceptions.OrderException;
import com.bayzdelivery.exceptions.PersonException;
import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.enums.OrderStatus;
import com.bayzdelivery.model.enums.PersonType;
import com.bayzdelivery.repositories.DeliveryRepository;
import com.bayzdelivery.repositories.OrderRepository;
import com.bayzdelivery.repositories.PersonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class DeliveryServiceImpl implements DeliveryService {

    private static final Logger LOG = LoggerFactory.getLogger(DeliveryServiceImpl.class);

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    @Transactional
    public Delivery pickDelivery(Long deliveryManId, Long orderId, Double distance, Instant startTime) {
        Optional<Person> deliverymanOptional = personRepository.findById(deliveryManId);
        Optional<Order> orderOptional = orderRepository.findById(orderId);

        if (deliverymanOptional.isEmpty()){
            throw new PersonException("Invalid delivery man", HttpStatus.BAD_REQUEST);
        }
        if(deliverymanOptional.get().getPersonType() != PersonType.DELIVERY_MAN){
            throw new PersonException("Person is not a delivery man", HttpStatus.FORBIDDEN);
        }

        if (orderOptional.isEmpty()) {
            throw new OrderException("Invalid order", HttpStatus.BAD_REQUEST);
        }

        Person deliveryMan = deliverymanOptional.get();
        Order order = orderOptional.get();

        Optional<Delivery> activeDelivery = deliveryRepository.hasActiveDeliveryForDeliveryMan(
                deliveryMan, startTime);
        if (activeDelivery.isPresent()) {
            throw new DeliveryException("Delivery man is already assigned to an active delivery", HttpStatus.CONFLICT);
        }

        boolean orderDelivered = deliveryRepository.existsByOrder(order);
        if (orderDelivered) {
            throw new OrderException("Order is already picked up", HttpStatus.CONFLICT);
        }

        Double commission = order.getPrice() * 0.05 + distance * 0.5;

        Delivery delivery = new Delivery();
        delivery.setDeliveryMan(deliveryMan);
        order.setOrderStatus(OrderStatus.ON_PROCESS);
        delivery.setOrder(order);
        delivery.setDistance(distance);
        delivery.setCommission(commission);
        delivery.setStartTime(startTime);

        LOG.info("Delivery with orderId: {}, and deliveryManId: {} is on process", orderId, deliveryManId);

        return deliveryRepository.save(delivery);
    }

    @Override
    public Delivery completeDelivery(Long deliveryManId, Long orderId) {

        Optional<Person> deliveryManOptional = personRepository.findById(deliveryManId);
        Optional<Delivery> deliveryOptional = deliveryRepository.findByOrderId(orderId);

        Delivery delivery = checkIfDeliveryIsOnProcess(deliveryOptional, deliveryManOptional);

        Order order = delivery.getOrder();
        if (order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new OrderException("Order is already completed", HttpStatus.CONFLICT);
        }
        order.setOrderStatus(OrderStatus.DELIVERED);
        delivery.setEndTime(Instant.now());
        delivery.setOrder(order);

        LOG.info("Delivery with orderId: {}, and deliveryManId: {} is delivered", orderId, deliveryManId);

        orderRepository.save(order);
        return deliveryRepository.save(delivery);
    }

    private static Delivery checkIfDeliveryIsOnProcess(Optional<Delivery> deliveryOptional, Optional<Person> deliveryManOptional) {
        if (deliveryOptional.isEmpty()) {
            throw new DeliveryException("Invalid delivery", HttpStatus.BAD_REQUEST);
        }
        if (deliveryManOptional.isEmpty()) {
            throw new PersonException("Invalid delivery man", HttpStatus.BAD_REQUEST);
        }
        Person deliveryMan = deliveryManOptional.get();
        Delivery delivery = deliveryOptional.get();

        if (deliveryMan.getPersonType() != PersonType.DELIVERY_MAN) {
            throw new PersonException("Person is not a delivery man", HttpStatus.FORBIDDEN);
        }
        if (!deliveryMan.getId().equals(delivery.getDeliveryMan().getId())) {
            throw new DeliveryException("Delivery man does not match the assigned delivery man", HttpStatus.FORBIDDEN);
        }
        return delivery;
    }

    @Override
    public Delivery save(Delivery delivery) {
        return deliveryRepository.save(delivery);
    }

    @Override
    public Delivery findById(Long deliveryId) {
        Optional<Delivery> optionalDelivery = deliveryRepository.findById(deliveryId);
        if (optionalDelivery.isPresent()) {
            return optionalDelivery.get();
        } else return null;
    }
}
