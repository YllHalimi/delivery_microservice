package com.bayzdelivery.controller;

import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.dto.CompleteDeliveryRequest;
import com.bayzdelivery.model.dto.PickDeliveryRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.bayzdelivery.service.DeliveryService;

@RestController
public class DeliveryController {

    @Autowired
    DeliveryService deliveryService;

    @PostMapping(path = "/deliveries/pick")
    public ResponseEntity<Delivery> createAndProcessDelivery(@RequestBody PickDeliveryRequest pickDeliveryRequest) {
        Delivery delivery = deliveryService.pickDelivery(
                pickDeliveryRequest.getDeliveryManId(),
                pickDeliveryRequest.getOrderId(),
                pickDeliveryRequest.getDistance(),
                pickDeliveryRequest.getStartTime()

        );
        return ResponseEntity.ok(delivery);
    }

    @PostMapping(path = "/deliveries/complete")
    public ResponseEntity<Delivery> completeDelivery(@RequestBody CompleteDeliveryRequest completeDeliveryRequest) {
        Delivery delivery = deliveryService.completeDelivery(
                completeDeliveryRequest.getDeliveryManId(),
                completeDeliveryRequest.getOrderId()
        );
        return ResponseEntity.ok(delivery);
    }

    @GetMapping(path = "/delivery/{delivery-id}")
    public ResponseEntity<Delivery> getDeliveryById(@PathVariable(name = "delivery-id", required = true) Long deliveryId) {
        Delivery delivery = deliveryService.findById(deliveryId);
        if (delivery != null)
            return ResponseEntity.ok(delivery);
        return ResponseEntity.notFound().build();
    }
}
