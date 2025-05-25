package com.bayzdelivery.service;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DeliveryServiceImplTest {

    @InjectMocks
    private DeliveryServiceImpl deliveryService;

    @Mock
    private DeliveryRepository deliveryRepository;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private OrderRepository orderRepository;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testPickDeliveryFailsWhenDeliveryManNotFound() {
        when(personRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(PersonException.class, () ->
                deliveryService.pickDelivery(1L, 1L, 2.0, Instant.now())
        );
    }

    @Test
    public void testPickDeliveryFailsWhenNotDeliveryMan() {
        Person person = new Person();
        person.setPersonType(PersonType.CUSTOMER);
        when(personRepository.findById(1L)).thenReturn(Optional.of(person));

        assertThrows(PersonException.class, () ->
                deliveryService.pickDelivery(1L, 1L, 2.0, Instant.now())
        );
    }

    @Test
    public void testPickDeliveryFailsWhenOrderNotFound() {
        Person deliveryMan = new Person();
        deliveryMan.setPersonType(PersonType.DELIVERY_MAN);
        when(personRepository.findById(1L)).thenReturn(Optional.of(deliveryMan));
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(OrderException.class, () ->
                deliveryService.pickDelivery(1L, 1L, 2.0, Instant.now())
        );
    }

    @Test
    public void testPickDeliverySuccess() {
        Person deliveryMan = new Person();
        deliveryMan.setId(1L);
        deliveryMan.setPersonType(PersonType.DELIVERY_MAN);

        Order order = new Order();
        order.setId(1L);
        order.setPrice(100.0);
        order.setOrderStatus(OrderStatus.CREATED);

        when(personRepository.findById(1L)).thenReturn(Optional.of(deliveryMan));
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(deliveryRepository.hasActiveDeliveryForDeliveryMan(eq(deliveryMan), any()))
                .thenReturn(Optional.empty());
        when(deliveryRepository.existsByOrder(order)).thenReturn(false);

        Delivery expectedDelivery = new Delivery();
        expectedDelivery.setOrder(order);
        expectedDelivery.setDeliveryMan(deliveryMan);
        when(deliveryRepository.save(any(Delivery.class))).thenReturn(expectedDelivery);

        Delivery result = deliveryService.pickDelivery(1L, 1L, 5.0, Instant.now());

        assertNotNull(result);
        assertEquals(deliveryMan, result.getDeliveryMan());
        assertEquals(order, result.getOrder());
    }

    @Test
    public void testCompleteDeliverySuccess() {
        Person deliveryMan = new Person();
        deliveryMan.setPersonType(PersonType.DELIVERY_MAN);
        deliveryMan.setId(1L);

        Person customer = new Person();
        customer.setPersonType(PersonType.CUSTOMER);
        customer.setId(2L);

        Order order = new Order();
        order.setId(1L);
        order.setCustomer(customer);
        order.setOrderStatus(OrderStatus.ON_PROCESS);

        Delivery delivery = new Delivery();
        delivery.setOrder(order);
        delivery.setDeliveryMan(deliveryMan);

        when(personRepository.findById(1L)).thenReturn(Optional.of(deliveryMan));
        when(deliveryRepository.findByOrderId(1L)).thenReturn(Optional.of(delivery));
        when(deliveryRepository.save(delivery)).thenReturn(delivery);

        Delivery result = deliveryService.completeDelivery(1L, 1L);

        assertEquals(OrderStatus.DELIVERED, result.getOrder().getOrderStatus());
        assertNotNull(result.getEndTime());
    }

    @Test
    public void testGetDeliveryCommissionOverview() {
        Instant start = Instant.now().minusSeconds(3600);
        Instant end = Instant.now();

        DeliveryManStatsIProjection projection = mock(DeliveryManStatsIProjection.class);
        when(projection.getDeliveryManID()).thenReturn(1L);

        List<DeliveryManStatsIProjection> projections = Collections.singletonList(projection);
        Page<DeliveryManStatsIProjection> page = new PageImpl<>(projections);

        when(deliveryRepository.getDeliveryManWithTotalCommission(start, end, PageRequest.of(0, 3)))
                .thenReturn(page);
        when(deliveryRepository.findOverallAverageCommission(start, end)).thenReturn(42.0);

        DeliveryCommissionOverview result = deliveryService.getDeliveryCommissionOverview(start, end);

        assertEquals(42.0, result.getAverageCommissionOfAllDeliveryMans(), 0.01);
        assertEquals(1, result.getTopDeliveryMans().size());
    }

    @Test
    public void testFindDelayedDeliveries() {
        Instant delayedTime = Instant.now().minusSeconds(600);
        List<Delivery> mockList = Arrays.asList(new Delivery(), new Delivery());

        when(deliveryRepository.findDelayedDeliveries(delayedTime)).thenReturn(mockList);

        List<Delivery> result = deliveryService.findDelayedDeliveries(delayedTime);
        assertEquals(2, result.size());
    }
}
