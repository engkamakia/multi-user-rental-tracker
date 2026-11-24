package com.rentaltracker.domain;

import java.time.LocalDateTime;

public class Rental {

    private int id;
    private int itemId;
    private int renterId;
    private LocalDateTime startTime;
    private LocalDateTime dueDate;
    private LocalDateTime returnedAt;
    private RentalStatus status;

    public Rental(int id, int itemId, int renterId,
            LocalDateTime startTime, LocalDateTime dueDate,
            LocalDateTime returnedAt, RentalStatus status) {
        this.id = id;
        this.itemId = itemId;
        this.renterId = renterId;
        this.startTime = startTime;
        this.dueDate = dueDate;
        this.returnedAt = returnedAt;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getItemId() {
        return itemId;
    }

    public int getRenterId() {
        return renterId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getDueDate() {
        return dueDate;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public void close() {
    this.status = RentalStatus.CLOSED;
    this.returnedAt = LocalDateTime.now();
}
}