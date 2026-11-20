package com.rentaltracker.domain;

import java.time.LocalDateTime;

public class User {

    private int id;
    private String username;
    private LocalDateTime createdAt;

    public User(int id, String username, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.createdAt = createdAt;
    }

}