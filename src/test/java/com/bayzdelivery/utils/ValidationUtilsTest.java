package com.bayzdelivery.utils;

import com.bayzdelivery.exceptions.DeliveryException;
import com.bayzdelivery.exceptions.PersonException;
import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.enums.PersonType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class ValidationUtilsTest {

    private Person deliveryMan;
    private Delivery delivery;

    @BeforeEach
    public void setUp() {
        deliveryMan = new Person();
        deliveryMan.setId(1L);
        deliveryMan.setPersonType(PersonType.DELIVERY_MAN);

        delivery = new Delivery();
        delivery.setDeliveryMan(deliveryMan);
    }

    @Test
    public void testCheckIfDeliveryIsOnProcess_DeliveryNotFound() {
        Person validDeliveryMan = deliveryMan;
        Optional<Delivery> emptyDelivery = Optional.empty();

        DeliveryException exception = assertThrows(DeliveryException.class, () -> ValidationUtils.checkIfDeliveryIsOnProcess(emptyDelivery, Optional.of(validDeliveryMan)));

        assertEquals("Invalid delivery", exception.getMessage());
    }

    @Test
    public void testCheckIfDeliveryIsOnProcess_DeliveryManNotFound() {
        Delivery validDelivery = delivery;

        PersonException exception = assertThrows(PersonException.class, () -> ValidationUtils.checkIfDeliveryIsOnProcess(Optional.of(validDelivery), Optional.empty()));

        assertEquals("Invalid delivery man", exception.getMessage());
    }

    @Test
    public void testCheckIfDeliveryIsOnProcess_InvalidPersonType() {
        deliveryMan.setPersonType(PersonType.CUSTOMER);

        PersonException exception = assertThrows(PersonException.class, () -> ValidationUtils.checkIfDeliveryIsOnProcess(Optional.of(delivery), Optional.of(deliveryMan)));

        assertEquals("Person is not a delivery man", exception.getMessage());
    }

    @Test
    public void testCheckIfDeliveryIsOnProcess_DeliveryManMismatch() {
        Person anotherDeliveryMan = new Person();
        anotherDeliveryMan.setId(2L);
        anotherDeliveryMan.setPersonType(PersonType.DELIVERY_MAN);

        DeliveryException exception = assertThrows(DeliveryException.class, () -> ValidationUtils.checkIfDeliveryIsOnProcess(Optional.of(delivery), Optional.of(anotherDeliveryMan)));

        assertEquals("Delivery man does not match the assigned delivery man", exception.getMessage());
    }

    @Test
    public void testCheckIfDeliveryIsOnProcess_Success() {
        Delivery result = ValidationUtils.checkIfDeliveryIsOnProcess(Optional.of(delivery), Optional.of(deliveryMan));
        assertNotNull(result);
        assertEquals(delivery, result);
    }

    @Test
    public void testIsValidRole_WithValidRoles() {
        assertTrue(ValidationUtils.isValidRole(PersonType.CUSTOMER));
        assertTrue(ValidationUtils.isValidRole(PersonType.DELIVERY_MAN));
    }

    @Test
    public void testIsValidRole_WithNullRole() {
        assertFalse(ValidationUtils.isValidRole(null));
    }
}
