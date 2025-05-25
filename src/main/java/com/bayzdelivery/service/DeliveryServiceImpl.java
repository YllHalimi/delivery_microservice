package com.bayzdelivery.service;

import com.bayzdelivery.exceptions.DeliveryException;
import com.bayzdelivery.exceptions.OrderException;
import com.bayzdelivery.exceptions.PersonException;
import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.dto.DeliveryCommissionOverview;
import com.bayzdelivery.model.enums.OrderStatus;
import com.bayzdelivery.model.enums.PersonType;
import com.bayzdelivery.model.projection.DeliveryManStatsIProjection;
import com.bayzdelivery.repositories.DeliveryRepository;
import com.bayzdelivery.repositories.OrderRepository;
import com.bayzdelivery.repositories.PersonRepository;
import com.bayzdelivery.utils.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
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

        if (deliverymanOptional.isEmpty()) {
            throw new PersonException("Invalid delivery man", HttpStatus.BAD_REQUEST);
        }
        if (deliverymanOptional.get().getPersonType() != PersonType.DELIVERY_MAN) {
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
    @Transactional
    public Delivery completeDelivery(Long deliveryManId, Long orderId) {

        Optional<Person> deliveryManOptional = personRepository.findById(deliveryManId);
        Optional<Delivery> deliveryOptional = deliveryRepository.findByOrderId(orderId);

        Delivery delivery = ValidationUtils.checkIfDeliveryIsOnProcess(deliveryOptional, deliveryManOptional);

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

    @Override
    public DeliveryCommissionOverview getDeliveryCommissionOverview(Instant startTime, Instant endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start time and end time must not be null");
        }
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        List<DeliveryManStatsIProjection> topDeliveryMans = findTop3DeliveryMan(startTime, endTime);
        Double overallAverageCommission = deliveryRepository.findOverallAverageCommission(startTime, endTime);
        LOG.info("Overall average commission: {}", overallAverageCommission);
        if (overallAverageCommission == null) {
            overallAverageCommission = 0.0;
        }

        DeliveryCommissionOverview response = new DeliveryCommissionOverview();
        response.setTopDeliveryMans(topDeliveryMans);
        response.setAverageCommissionOfAllDeliveryMans(overallAverageCommission);
        return response;
    }

    private List<DeliveryManStatsIProjection> findTop3DeliveryMan(Instant startTime, Instant endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Start time and end time must not be null");
        }
        if (startTime.isAfter(endTime)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }

        PageRequest pageRequest = PageRequest.of(0, 3);
        Page<DeliveryManStatsIProjection> page = deliveryRepository.getDeliveryManWithTotalCommission(startTime, endTime, pageRequest);

        List<DeliveryManStatsIProjection> top3DeliveryMans;
        if (!page.getContent().isEmpty()) {
            top3DeliveryMans = page.getContent();
        } else {
            top3DeliveryMans = new ArrayList<>();
        }

        return top3DeliveryMans;
    }

    @Override
    public List<Delivery> findDelayedDeliveries(Instant delayedTime) {
        return deliveryRepository.findDelayedDeliveries(delayedTime);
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
