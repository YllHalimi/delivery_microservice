package com.bayzdelivery.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "delivery")
public class Delivery implements Serializable{

  private static final long serialVersionUID = 123765351514001L;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @NotNull
  @Column(name = "start_time")
  Instant startTime;

  @Column(name = "end_time")
  Instant endTime;

  @Positive
  @NotNull
  @Column(name = "distance")
  Double distance;

  @Positive
  @NotNull
  @Column(name = "price")
  Double price;

  @Positive
  @NotNull
  @Column(name = "commission")
  Double commission;

  @ManyToOne
  @JoinColumn(name = "delivery_man_id", referencedColumnName = "id")
  Person deliveryMan;

  @ManyToOne
  @JoinColumn(name = "customer_id", referencedColumnName = "id")
  Person customer;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Instant getStartTime() {
    return startTime;
  }

  public void setStartTime(Instant startTime) {
    this.startTime = startTime;
  }

  public Instant getEndTime() {
    return endTime;
  }

  public void setEndTime(Instant endTime) {
    this.endTime = endTime;
  }

  public Double getDistance() {
    return distance;
  }

  public void setDistance(Double distance) {
    this.distance = distance;
  }

  public Double getPrice() {
    return price;
  }

  public void setPrice(Double price) {
    this.price = price;
  }

  public Double getCommission() {
    return commission;
  }

  public void setCommission(Double commission) {
    this.commission = commission;
  }

  public Person getDeliveryMan() {
    return deliveryMan;
  }

  public void setDeliveryMan(Person deliveryMan) {
    this.deliveryMan = deliveryMan;
  }

  public Person getCustomer() {
    return customer;
  }

  public void setCustomer(Person customer) {
    this.customer = customer;
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) return false;
    Delivery delivery = (Delivery) o;
    return Objects.equals(id, delivery.id) && Objects.equals(startTime, delivery.startTime) && Objects.equals(endTime, delivery.endTime) && Objects.equals(distance, delivery.distance) && Objects.equals(price, delivery.price) && Objects.equals(commission, delivery.commission) && Objects.equals(deliveryMan, delivery.deliveryMan) && Objects.equals(customer, delivery.customer);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, startTime, endTime, distance, price, commission, deliveryMan, customer);
  }

  @Override
    public String toString() {
        return "Delivery [id=" + id + ", startTime=" + startTime + ", endTime=" + endTime + ", distance=" + distance + ", price=" + price + ", commission=" + commission + ", deliveryMan=" + deliveryMan + ", customer=" + customer + "]";
    }
}
