package com.amtics.backend.restaurant;

import jakarta.persistence.*;

@Entity
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(unique = true)
    private Long ownerId;
    private boolean approved;

    protected Restaurant() {

    }
    public Restaurant(String name, Long ownerId) {
        this.name = name;
        this.ownerId = ownerId;
    }
    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public boolean isApproved() {
        return approved;
    }
    public void approve() {
        approved = true;
    }
}