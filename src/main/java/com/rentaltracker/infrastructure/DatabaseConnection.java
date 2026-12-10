
package com.rentaltracker.infrastructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.rentaltracker.exception.DatabaseConnectionException;

public class DatabaseConnection {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(DatabaseConnection.class);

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

            LOGGER.atInfo()
                    .addKeyValue("event", "DATABASE_CONNECTION_OPENED")
                    .addKeyValue("database", "SQLite")
                    .log("Database connection established.");

            return connection;

        } catch (SQLException e) {

            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException closeException) {
                    e.addSuppressed(closeException);
                }
            }

            LOGGER.atError()
                    .addKeyValue("event", "DATABASE_CONNECTION_FAILED")
                    .addKeyValue("database", "SQLite")
                    .setCause(e)
                    .log("Unable to connect to the database.");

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

            String schema = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
            );

            String[] statements = schema.split(";");

            try (Statement statement = connection.createStatement()) {
                for (String sql : statements) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }

            LOGGER.atInfo()
                    .addKeyValue("event", "DATABASE_INITIALIZED")
                    .addKeyValue("database", "SQLite")
                    .log("Database schema initialized successfully.");

        } catch (SQLException | IOException e) {

            LOGGER.atError()
                    .addKeyValue("event", "DATABASE_INITIALIZATION_FAILED")
                    .addKeyValue("database", "SQLite")
                    .setCause(e)
                    .log("Database initialization failed.");

            throw e;
        }
    }
}
