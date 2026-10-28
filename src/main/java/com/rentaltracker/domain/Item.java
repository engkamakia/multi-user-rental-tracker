package com.rentaltracker.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.util.Objects;

public class Item {

    private final int id;
    private final String name;
    private final String description;
    private final BigDecimal dailyCost;
    private ItemStatus status;
    private final int ownerId;
    private final LocalDateTime listedAt;

    public Item( int id, String name, String description, BigDecimal dailyCost, int ownerId, LocalDateTime listedAt) {

    this.id = id;
    this.name = Objects.requireNonNull(name, "Item name cannot be null").trim();
    this.description = Objects.requireNonNull(description, "Description cannot be null").trim();
    this.dailyCost = Objects.requireNonNull(dailyCost, "Daily cost cannot be null");
    this.ownerId = ownerId;
    this.listedAt = Objects.requireNonNull(listedAt, "Listing timestamp cannot be null");

    if (this.name.isBlank()) {
        throw new IllegalArgumentException("Item name cannot be blank");
    }

    if (this.dailyCost.compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("Daily cost cannot be negative");
    }

    this.status = ItemStatus.AVAILABLE;
    }
    public void delist() {
        if (status == ItemStatus.UNLISTED) {
            throw new IllegalStateException("Item is already unlisted");
        }
        status = ItemStatus.UNLISTED;
    }

    public void relist() {
        if (status != ItemStatus.UNLISTED) {
            throw new IllegalStateException("Only unlisted items can be relisted");
        }

        status = ItemStatus.AVAILABLE;
    }
    public int getId() {
    return id;
}

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getDailyCost() {
        return dailyCost;
    }

    public ItemStatus getStatus() {
        return status;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public LocalDateTime getListedAt() {
        return listedAt;
    }
}