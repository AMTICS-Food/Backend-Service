package com.amtics.backend.order;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "food_order", uniqueConstraints = @UniqueConstraint(columnNames = {"restaurantId", "pickupCode"}))
public class FoodOrder {
    @Embeddable
    public record Line(
            String itemName,
            int unitPricePaise,
            int quantity
    ) {}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private long version;
    private Long studentId;
    private Long restaurantId;
    @ElementCollection(fetch = FetchType.EAGER)
    private List<Line> lines = new ArrayList<>();
    private int totalPaise;
    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING_PAYMENT;
    private String gatewayOrderId;
    private String paymentId;
    @JsonIgnore
    private String pickupCode; // cleared after collection, so the code can't be reused
    private Instant createdAt = Instant.now();

    protected FoodOrder() {}
    public FoodOrder(Long studentId, Long restaurantId, List<Line> lines) {
        this.studentId = studentId;
        this.restaurantId = restaurantId;
        this.lines = new ArrayList<>(lines);
        this.totalPaise = lines.stream().mapToInt(l -> l.unitPricePaise() * l.quantity()).sum();
    }

    public void awaitPayment(String gatewayOrderId) { this.gatewayOrderId = gatewayOrderId; }
    public void paid(String paymentId, String pickupCode) {
        this.paymentId = paymentId;
        this.pickupCode = pickupCode;
        this.status = OrderStatus.PAID;
    }

    public void ready() { status = OrderStatus.READY; }
    public void collected() {
        status = OrderStatus.COLLECTED;
        pickupCode = null;
    }

    public Long getId() {
        return id;
    }
    public Long getStudentId() {
        return studentId;
    }
    public Long getRestaurantId() {
        return restaurantId;
    }
    public List<Line> getLines() {
        return lines;
    }
    public int getTotalPaise() {
        return totalPaise;
    }
    public OrderStatus getStatus() {
        return status;
    }
    public String getGatewayOrderId() {
        return gatewayOrderId;
    }
    public String getPickupCode() {
        return pickupCode;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
}
