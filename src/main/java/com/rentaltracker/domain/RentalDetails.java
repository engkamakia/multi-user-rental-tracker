package com.rentaltracker.domain;

import java.time.LocalDateTime;

public class RentalDetails {

    private int rentalId;
    private String itemName;
    private String renterUsername;
    private LocalDateTime dueDate;
    private RentalStatus status;

    public RentalDetails(
            int rentalId,
            String itemName,
            String renterUsername,
            LocalDateTime dueDate,
            RentalStatus status) {
        this.rentalId = rentalId;
        this.itemName = itemName;
        this.renterUsername = renterUsername;
        this.dueDate = dueDate;
        this.status = status;
    }

    public int getRentalId() {
        return rentalId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getRenterUsername() {
        return renterUsername;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public RentalStatus getStatus() {
        return status;
    }
}