package com.rentaltracker.repository;

import com.rentaltracker.infrastructure.DatabaseConnection;

public class RentalRepository {

    private final DatabaseConnection databaseConnection;

    public RentalRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }
}