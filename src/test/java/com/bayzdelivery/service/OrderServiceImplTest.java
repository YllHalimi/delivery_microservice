package com.bayzdelivery.service;

import com.bayzdelivery.exceptions.PersonException;
import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.enums.OrderStatus;
import com.bayzdelivery.model.enums.PersonType;
import com.bayzdelivery.repositories.OrderRepository;
import com.bayzdelivery.repositories.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Person customer;
    private Order sampleOrder;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);

        customer = new Person();
        customer.setId(1L);
        customer.setEmail("customer@example.com");
        customer.setRegistrationNumber("REG-001");
        customer.setPersonType(PersonType.CUSTOMER);

        sampleOrder = new Order();
        sampleOrder.setId(10L);
        sampleOrder.setName("Burger");
        sampleOrder.setPrice(15.0);
        sampleOrder.setCustomer(customer);
        sampleOrder.setOrderStatus(OrderStatus.CREATED);
    }

    @Test
    public void testCreateOrder_Success() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

        Order result = orderService.createOrder(1L, "Burger", 15.0);

        assertNotNull(result);
        assertEquals("Burger", result.getName());
        assertEquals(15.0, result.getPrice());
        assertEquals(OrderStatus.CREATED, result.getOrderStatus());
        assertEquals(customer, result.getCustomer());

        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    public void testCreateOrder_InvalidCustomer_ThrowsException() {
        when(personRepository.findById(99L)).thenReturn(Optional.empty());

        PersonException exception = assertThrows(PersonException.class, () ->
                orderService.createOrder(99L, "Pizza", 20.0));

        assertTrue(exception.getMessage().contains("Invalid customer"));
    }

    @Test
    public void testCreateOrder_PersonIsNotCustomer_ThrowsException() {
        Person deliveryMan = new Person();
        deliveryMan.setId(2L);
        deliveryMan.setPersonType(PersonType.DELIVERY_MAN);

        when(personRepository.findById(2L)).thenReturn(Optional.of(deliveryMan));

        PersonException exception = assertThrows(PersonException.class, () ->
                orderService.createOrder(2L, "Sushi", 18.0));
        System.out.println(exception.getMessage());
        assertTrue(exception.getMessage().contains("Invalid customer"));
    }

    @Test
    public void testGetOrdersByStatus_ReturnsOrders() {
        Pageable pageable = mock(Pageable.class);
        Page<Order> page = new PageImpl<>(Arrays.asList(sampleOrder));

        when(orderRepository.findOrdersByOrderStatus(OrderStatus.CREATED, pageable))
                .thenReturn(page);

        Page<Order> result = orderService.getOrdersByStatus(OrderStatus.CREATED, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("Burger", result.getContent().get(0).getName());
        assertEquals(OrderStatus.CREATED, result.getContent().get(0).getOrderStatus());
    }
}
