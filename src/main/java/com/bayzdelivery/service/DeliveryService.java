package com.bayzdelivery.service;

import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.dto.DeliveryCommissionOverview;
import com.bayzdelivery.model.projection.DeliveryManStatsIProjection;

import java.time.Instant;
import java.util.List;

public interface DeliveryService {

    Delivery save(Delivery delivery);

    Delivery findById(Long deliveryId);

    Delivery pickDelivery(Long deliveryManId, Long orderId, Double distance,
                            Instant startTime);
    Delivery completeDelivery(Long deliveryManId, Long orderId);

    DeliveryCommissionOverview getDeliveryCommissionOverview(Instant startTime, Instant endTime);

    List<Delivery> findDelayedDeliveries(Instant delayedTime);

}
