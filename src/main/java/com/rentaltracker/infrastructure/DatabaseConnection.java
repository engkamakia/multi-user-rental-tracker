package com.rentaltracker.infrastructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:rental_tracker.db";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}