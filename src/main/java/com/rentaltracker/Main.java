package com.rentaltracker;

import com.rentaltracker.infrastructure.DatabaseConnection;

import java.sql.SQLException;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        DatabaseConnection databaseConnection = new DatabaseConnection();

        try {
            databaseConnection.initializeDatabase();

            System.out.println("Database initialized successfully!");

        } catch (SQLException | IOException e) {
            System.out.println("Database initialization failed: " + e.getMessage());
        }
    }
}