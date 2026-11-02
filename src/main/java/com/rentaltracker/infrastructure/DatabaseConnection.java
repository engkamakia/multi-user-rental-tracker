package com.rentaltracker.infrastructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.io.InputStream;
import java.io.IOException;
import java.sql.Statement;

import java.nio.charset.StandardCharsets;

public class DatabaseConnection {

    private final String databaseUrl;

    public DatabaseConnection(String databaseUrl) {
    this.databaseUrl = databaseUrl;
    }
    
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(databaseUrl);
        try {
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                
            }

            initializeSchema(connection);
            return connection;
        } catch (SQLException | IOException exception) {
            try {
                connection.close();
            } catch (SQLException closeException) {
                exception.addSuppressed(closeException);
            }

            if (exception instanceof SQLException sqlException) {
                throw sqlException;
            }

            throw new SQLException("Failed to load database schema", exception);
        }
    }


    private String loadSchema() throws IOException {

        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database/schema.sql")) {
            if (input == null) {
                throw new IOException("database/schema.sql was not found");
            }

            return new String( input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }


    
    private void initializeSchema(Connection connection) throws SQLException, IOException {

        String schema = loadSchema();

        try (Statement statement = connection.createStatement()) {
            for (String sql : schema.split(";")) {
                if (!sql.isBlank()) {
                    statement.execute(sql);
                }
            }
        }
    }

}