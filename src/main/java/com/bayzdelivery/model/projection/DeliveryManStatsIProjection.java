package com.bayzdelivery.model.projection;

public interface DeliveryManStatsIProjection {
    Long getDeliveryManID();
    Long getDeliveryCompletedNumber();
    String getDeliveryManName();
    Double getTotalCommission();
    Double getAverageCommission();
}
