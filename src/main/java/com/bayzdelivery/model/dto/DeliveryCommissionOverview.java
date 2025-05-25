package com.bayzdelivery.model.dto;

import com.bayzdelivery.model.projection.DeliveryManStatsIProjection;

import java.util.List;

public class DeliveryCommissionOverview {
   private Double AverageCommissionOfAllDeliveryMans;
   private List<DeliveryManStatsIProjection> topDeliveryMans;

    public List<DeliveryManStatsIProjection> getTopDeliveryMans() {
        return topDeliveryMans;
    }

    public void setTopDeliveryMans(List<DeliveryManStatsIProjection> topDeliveryMans) {
        this.topDeliveryMans = topDeliveryMans;
    }

    public Double getAverageCommissionOfAllDeliveryMans() {
        return AverageCommissionOfAllDeliveryMans;
    }

    public void setAverageCommissionOfAllDeliveryMans(Double averageCommissionOfAllDeliveryMans) {
        AverageCommissionOfAllDeliveryMans = averageCommissionOfAllDeliveryMans;
    }
}
