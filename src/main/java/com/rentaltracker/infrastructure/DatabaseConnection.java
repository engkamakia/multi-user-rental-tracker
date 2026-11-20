package com.rentaltracker.infrastructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:rental_tracker.db";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public void initializeDatabase() throws SQLException, IOException {

        try (Connection connection = connect();
             InputStream input = getClass().getClassLoader()
                     .getResourceAsStream("database/schema.sql")) {

            if (input == null) {
                throw new IOException("Database schema file not found!");
            }

            String schema = new String(input.readAllBytes(), StandardCharsets.UTF_8);

            String[] statements = schema.split(";");

            try (Statement statement = connection.createStatement()) {
                for (String sql : statements) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }
        }
    }
}