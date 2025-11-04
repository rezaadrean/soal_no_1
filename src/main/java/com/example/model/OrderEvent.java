package com.example.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderEvent {
  public String orderId;
  public String userId;
  public java.util.List<Item> items;
  public String currency;     // e.g. IDR
  public Double discountPct;  // e.g. 0.1 for 10%
  public String createdAt;    // ISO string

  public static class Item {
    public String sku;
    public Integer qty;
    public Double unitPrice;
  }
}
