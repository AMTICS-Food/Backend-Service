package com.amtics.backend.restaurant;

import jakarta.persistence.*;

@Entity
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long restaurantId;
    private String name;
    private int pricePaise;
    private boolean available;

    protected MenuItem() {

    }
    public MenuItem(Long restaurantId) {
        this.restaurantId = restaurantId;
    }
    public void update(String name, int pricePaise, boolean available) {
        this.name = name;
        this.pricePaise = pricePaise;
        this.available = available;
    }
    public Long getId() {
        return id;
    }
    public Long getRestaurantId() {
        return restaurantId;
    }
    public String getName() {
        return name;
    }
    public int getPricePaise() {
        return pricePaise;
    }
    public boolean isAvailable() {
        return available;
    }
}
