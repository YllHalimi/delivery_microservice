package com.bayzdelivery.repositories;

import com.bayzdelivery.model.Delivery;
import com.bayzdelivery.model.Order;
import com.bayzdelivery.model.Person;
import com.bayzdelivery.model.projection.DeliveryManStatsIProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RestResource;

import java.time.Instant;
import java.util.List;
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


    @Query(nativeQuery = true, value = "SELECT " +
            "    d.delivery_man_id AS deliveryManId, " +
            "    p.name AS deliveryManName, " +
            "    COUNT(d.id) AS deliveryCompletedNumber, " +
            "    ROUND(CAST(SUM(d.commission) AS numeric), 2) AS totalCommission, " +
            "    ROUND(CAST(AVG(d.commission) AS numeric), 2) AS averageCommission "+
            "FROM delivery d " +
            "    JOIN \"order\" o ON d.order_id = o.id " +
            "    JOIN person p ON p.id = d.delivery_man_id " +
            "WHERE o.order_status = 'DELIVERED' " +
            "    AND d.end_time BETWEEN :start_time AND :end_time " +
            "GROUP BY d.delivery_man_id, p.name " +
            "ORDER BY totalCommission DESC")
    Page<DeliveryManStatsIProjection> getDeliveryManWithTotalCommission(
            @Param("start_time") Instant startTime,
            @Param("end_time") Instant endTime,
            Pageable pageable);

    @Query(nativeQuery = true, value = "select ROUND(CAST(AVG(d.commission) AS numeric), 2) from delivery d" +
            " join \"order\" o on o.id=d.order_id " +
            " where o.order_status = 'DELIVERED' " +
            " AND d.end_time BETWEEN :start_time AND :end_time")
    Double findOverallAverageCommission(@Param("start_time") Instant startTime, @Param("end_time") Instant endTime);

    @Query(nativeQuery = true, value = "SELECT * " +
            "    FROM delivery " +
            "    WHERE end_time IS NULL " +
            "      AND start_time <= :delayed_time")
    List<Delivery> findDelayedDeliveries(@Param("delayed_time") Instant delayedTime);
}
