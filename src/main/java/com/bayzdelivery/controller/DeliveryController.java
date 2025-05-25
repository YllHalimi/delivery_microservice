package com.bayzdelivery.controller;

import com.bayzdelivery.exceptions.DeliveryException;
import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.dto.CompleteDeliveryRequest;
import com.bayzdelivery.model.dto.DeliveryCommissionOverview;
import com.bayzdelivery.model.dto.PickDeliveryRequest;
import com.bayzdelivery.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("deliveries")
public class DeliveryController {

    @Autowired
    DeliveryService deliveryService;

    @PostMapping(path = "/pick")
    public ResponseEntity<Delivery> createAndProcessDelivery(@RequestBody PickDeliveryRequest pickDeliveryRequest) {
        Delivery delivery = deliveryService.pickDelivery(
                pickDeliveryRequest.getDeliveryManId(),
                pickDeliveryRequest.getOrderId(),
                pickDeliveryRequest.getDistance(),
                pickDeliveryRequest.getStartTime()

        );
        return ResponseEntity.ok(delivery);
    }

    @PostMapping(path = "/complete")
    public ResponseEntity<Delivery> completeDelivery(@RequestBody CompleteDeliveryRequest completeDeliveryRequest) {
        Delivery delivery = deliveryService.completeDelivery(
                completeDeliveryRequest.getDeliveryManId(),
                completeDeliveryRequest.getOrderId()
        );
        return ResponseEntity.ok(delivery);
    }

    @GetMapping(path = "/{delivery-id}")
    public ResponseEntity<Delivery> getDeliveryById(@PathVariable(name = "delivery-id", required = true) Long deliveryId) {
        Delivery delivery = deliveryService.findById(deliveryId);
        if (delivery != null)
            return ResponseEntity.ok(delivery);
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/commission-overview")
    public ResponseEntity<DeliveryCommissionOverview> getDeliveryCommissionOverview(@RequestParam("start-time") String startTime,
                                                                                    @RequestParam("end-time") String endTime) {
        try {
            Instant start = Instant.parse(startTime);
            Instant end = Instant.parse(endTime);
            DeliveryCommissionOverview response = deliveryService.getDeliveryCommissionOverview(start, end);
            return ResponseEntity.ok(response);
        } catch (DateTimeParseException e) {
            throw new DeliveryException("Invalid date format. Use ISO 8601 (e.g., 2025-01-01T00:00:00Z)", HttpStatus.BAD_REQUEST);
        }
    }
}

