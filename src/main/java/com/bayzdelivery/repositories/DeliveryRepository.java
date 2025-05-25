package com.bayzdelivery.repositories;

import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.Person;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RestResource;

import java.time.Instant;
import java.util.Optional;

@RestResource(exported = false)
public interface DeliveryRepository extends CrudRepository<Delivery, Long> {

    boolean existsByOrder(Order order);

    @Query("SELECT d FROM Delivery d WHERE d.deliveryMan = :deliveryMan " +
            "AND d.startTime=:startTime and d.endTime is null")
    Optional<Delivery> hasActiveDeliveryForDeliveryMan(@Param("deliveryMan") Person deliveryMan,
                                              @Param("startTime") Instant startTime);

@Query(nativeQuery = true, value = "Select * from delivery where order_id=:orderId")
    Optional<Delivery> findByOrderId(@Param("orderId") Long orderID);
}
