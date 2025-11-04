package com.example.stream;

import com.example.model.OrderEvent;
import com.example.entity.OrderEventEntity;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.smallrye.reactive.messaging.annotations.Blocking;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;

@ApplicationScoped
public class OrderProcessor {

  @Inject ObjectMapper mapper;

  @ConfigProperty(name = "app.sink", defaultValue = "KAFKA")
  String sink;

  // emitter untuk publish ke Kafka saat sink=KAFKA
  @Channel("enriched-orders")
  Emitter<String> out;

  @Incoming("orders")
  @Blocking // valid karena method return void (Incoming-only)
  public void process(String payload) throws Exception {
    OrderEvent e = mapper.readValue(payload, OrderEvent.class);

    double subtotal = e.items == null ? 0.0 :
            e.items.stream()
                    .mapToDouble(it -> (it.unitPrice == null ? 0.0 : it.unitPrice) * (it.qty == null ? 0 : it.qty))
                    .sum();

    double discountPct = e.discountPct == null ? 0.0 : e.discountPct;
    double discountAmount = subtotal * discountPct;
    double total = subtotal - discountAmount;

    var enriched = new LinkedHashMap<String, Object>();
    enriched.put("orderId", e.orderId);
    enriched.put("userId", e.userId);
    enriched.put("subtotal", round(subtotal));
    enriched.put("discountAmount", round(discountAmount));
    enriched.put("total", round(total));
    enriched.put("currency", e.currency == null ? "IDR" : e.currency);
    enriched.put("createdAt", e.createdAt);

    if ("DB".equalsIgnoreCase(sink)) {
      persistToDb(e, subtotal, discountAmount, total);
    } else {
      // publish ke topic enriched-orders
      out.send(mapper.writeValueAsString(enriched));
    }
  }

  @Transactional
  void persistToDb(OrderEvent e, double subtotal, double discountAmount, double total) {
    OrderEventEntity ent = new OrderEventEntity();
    ent.orderId = e.orderId;
    ent.userId = e.userId;
    ent.subtotal = round(subtotal);
    ent.discountAmount = round(discountAmount);
    ent.total = round(total);
    ent.currency = e.currency == null ? "IDR" : e.currency;
    ent.createdAt = parseTime(e.createdAt);
    ent.persist();
  }

  private double round(double v) {
    return Math.round(v * 100.0) / 100.0;
  }

  private OffsetDateTime parseTime(String iso) {
    if (iso == null || iso.isBlank()) return OffsetDateTime.now();
    return OffsetDateTime.parse(iso, DateTimeFormatter.ISO_DATE_TIME);
  }
}
