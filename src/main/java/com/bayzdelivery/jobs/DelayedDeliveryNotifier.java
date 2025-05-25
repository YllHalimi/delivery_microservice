package com.bayzdelivery.jobs;

import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.service.DeliveryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Component
@EnableScheduling
public class DelayedDeliveryNotifier {

    private static final Logger LOG = LoggerFactory.getLogger(DelayedDeliveryNotifier.class);

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private CustomerSupportNotifier customerSupportNotifier;

    /**
     * Use this method for the TASK 3
     */
    @Scheduled(fixedDelay = 30000)
    public void checkDelayedDeliveries() {
        Instant now = Instant.now();
        Instant delayedTime = now.minus(Duration.ofMinutes(45));
        List<Delivery> delayedDeliveries = deliveryService.findDelayedDeliveries(delayedTime);
        if (delayedDeliveries.isEmpty()) {
            LOG.info("No delayed deliveries found");
        } else {
            for (Delivery delayedDelivery : delayedDeliveries) {
                LOG.info("Delayed delivery with id: {}, orderId: {}, deliveryManId : {}: ", delayedDelivery.getId(),
                        delayedDelivery.getOrder().getId(), delayedDelivery.getDeliveryMan().getId());
                customerSupportNotifier.notifyCustomerSupport();
            }
        }
    }
}
