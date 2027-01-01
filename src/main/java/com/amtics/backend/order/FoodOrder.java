package com.amtics.backend.order;

import jakarta.persistence.*;

@Entity
@Table(name = "food_order", uniqueConstraints = @UniqueConstraint(columnNames = {"restaurantId", "pickupCode"}))
public class FoodOrder {
    @Embeddable
    public record Line(
            String itemName,
            int unitPricePaise,
            int quantity
    ) {}
}
