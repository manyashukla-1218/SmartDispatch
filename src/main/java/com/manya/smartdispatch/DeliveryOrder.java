package com.manya.smartdispatch;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "delivery_orders")
public class DeliveryOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String customerName;
    private double pickupLat;
    private double pickupLon;
    private double dropLat;
    private double dropLon;
    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.CREATED;
    @ManyToOne(fetch = FetchType.EAGER)
    private Rider rider;
    private Instant createdAt = Instant.now();

    protected DeliveryOrder() {}

    public DeliveryOrder(String customerName, double pickupLat, double pickupLon,
                         double dropLat, double dropLon) {
        this.customerName = customerName;
        this.pickupLat = pickupLat;
        this.pickupLon = pickupLon;
        this.dropLat = dropLat;
        this.dropLon = dropLon;
    }

    public void assign(Rider r) {
        rider = r;
        status = OrderStatus.ASSIGNED;
        r.markBusy();
    }

    public void setStatus(OrderStatus status) { this.status = status; }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public double getPickupLat() { return pickupLat; }
    public double getPickupLon() { return pickupLon; }
    public double getDropLat() { return dropLat; }
    public double getDropLon() { return dropLon; }
    public OrderStatus getStatus() { return status; }
    public Rider getRider() { return rider; }
    public Instant getCreatedAt() { return createdAt; }
}
