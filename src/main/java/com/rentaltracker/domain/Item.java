package com.rentaltracker.domain;

import java.time.LocalDateTime;

public class Item {

    private int id;
    private int ownerId;
    private String name;
    private String description;
    private double costPerDay;
    private String status;
    private LocalDateTime createdAt;

}