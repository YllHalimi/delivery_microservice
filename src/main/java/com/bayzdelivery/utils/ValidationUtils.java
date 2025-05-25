package com.bayzdelivery.utils;

import com.bayzdelivery.exceptions.DeliveryException;
import com.bayzdelivery.exceptions.PersonException;
import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.enums.PersonType;
import org.springframework.http.HttpStatus;

import java.util.Optional;

public class ValidationUtils {

    public static Delivery checkIfDeliveryIsOnProcess(Optional<Delivery> deliveryOptional, Optional<Person> deliveryManOptional) {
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

    public static boolean isValidRole(PersonType role) {
        for (PersonType validRole : PersonType.values()) {
            if (validRole == role) {
                return true;
            }
        }
        return false;
    }
}
