package com.rentaltracker.repository;

import com.rentaltracker.infrastructure.DatabaseConnection;

public class ItemRepository {

    private final DatabaseConnection databaseConnection;

    public ItemRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }
}