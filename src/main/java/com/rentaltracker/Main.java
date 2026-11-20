package com.rentaltracker;

import com.rentaltracker.infrastructure.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        DatabaseConnection databaseConnection = new DatabaseConnection();

        try (Connection connection = databaseConnection.connect()) {
            System.out.println("Database connected successfully!");

        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
    }
}