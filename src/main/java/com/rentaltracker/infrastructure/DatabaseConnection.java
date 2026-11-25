package com.rentaltracker.infrastructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import com.rentaltracker.exception.DatabaseConnectionException;

public class DatabaseConnection {

    private final String url;

    public DatabaseConnection() {
        this("jdbc:sqlite:rental_tracker.db");
    }

    public DatabaseConnection(String url) {
        this.url = url;
    }

    public Connection connect() {

        Connection connection = null;

        try {
            connection = DriverManager.getConnection(url);

            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }

            return connection;

        } catch (SQLException e) {

            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException closeException) {
                    e.addSuppressed(closeException);
                }
            }

            throw new DatabaseConnectionException(
                    "Unable to connect to the database.", e);
        }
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