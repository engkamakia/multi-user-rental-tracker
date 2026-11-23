package com.rentaltracker.domain;

import java.time.LocalDateTime;

public class Item {

    private int id;
    private int ownerId;
    private String name;
    private String description;
    private double costPerDay;
    private ItemStatus status;
    private LocalDateTime createdAt;

    public Item(int id, int ownerId, String name, String description,
            double costPerDay, ItemStatus status, LocalDateTime createdAt) {

        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
        this.description = description;
        this.costPerDay = costPerDay;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getCostPerDay() {
        return costPerDay;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}