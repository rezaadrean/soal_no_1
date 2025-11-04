package com.example.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "order_events")
public class OrderEventEntity extends PanacheEntity {

  @Column(nullable = false, unique = true)
  public String orderId;

  @Column(nullable = false)
  public String userId;

  @Column(nullable = false)
  public Double subtotal;

  @Column(nullable = false)
  public Double discountAmount;

  @Column(nullable = false)
  public Double total;

  @Column(nullable = false)
  public String currency;

  @Column(nullable = false)
  public OffsetDateTime createdAt;
}
