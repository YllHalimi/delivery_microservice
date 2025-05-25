package com.bayzdelivery.service;

import com.bayzdelivery.model.Delivery;

import java.time.Instant;

public interface DeliveryService {

    Delivery save(Delivery delivery);

    Delivery findById(Long deliveryId);

    Delivery pickDelivery(Long deliveryManId, Long orderId, Double distance,
                            Instant startTime);
    Delivery completeDelivery(Long deliveryManId, Long orderId);
}
