package com.rentaltracker.infrastructure;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Set;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;


import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DatabaseConnectionTest {

    @TempDir
    Path temporaryDirectory;

    private String createTemporaryDatabaseUrl() throws IOException {
        Path databaseFile = Files.createTempFile(
            temporaryDirectory,
            "rental-tracker-",
            ".db"
        );

        return "jdbc:sqlite:" + databaseFile.toAbsolutePath();
    }

    @Test
    void shouldOpenDatabaseConnection() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
        new DatabaseConnection(createTemporaryDatabaseUrl());
        try (Connection connection = databaseConnection.getConnection()) {
            assertNotNull(connection);
            assertFalse(connection.isClosed());
        }
    }

    
    @Test
    void shouldCreateAllRequiredTables() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
        new DatabaseConnection(createTemporaryDatabaseUrl());
        try (Connection connection = databaseConnection.getConnection();
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(
                    "SELECT name FROM sqlite_master WHERE type = 'table'")) {

            Set<String> tableNames = new java.util.HashSet<>();

            while (resultSet.next()) {
                tableNames.add(resultSet.getString("name"));
            }

            assertEquals(
                    Set.of("users", "listed_items", "rentals"),
                    tableNames
            );}
        }

        
    @Test
    void shouldRejectDuplicateUsernames() throws SQLException, IOException {
        DatabaseConnection databaseConnection = new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
            Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "INSERT INTO users (username) VALUES ('esther')"
            );

            assertThrows(SQLException.class, () ->
                    statement.executeUpdate(
                            "INSERT INTO users (username) VALUES ('esther')"
                    )
            );
        }
    }

    @Test
    void shouldRejectUserWithoutUsername() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
            Statement statement = connection.createStatement()) {

            assertThrows(SQLException.class, () ->
                    statement.executeUpdate(
                            "INSERT INTO users DEFAULT VALUES"
                    )
            );
        }
    }

    @Test
    void shouldRejectItemWithNonexistentOwner() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
            Statement statement = connection.createStatement()) {

            assertThrows(SQLException.class, () ->
                    statement.executeUpdate(
                            """
                            INSERT INTO listed_items
                            (owner_id, item_name, description, cost_per_day, status)
                            VALUES (999, 'Ladder', 'Aluminium ladder', 5, 'available')
                            """
                    )
            );
        }
    }    

    @Test
    void shouldRejectInvalidItemStatus() throws SQLException, IOException{
        DatabaseConnection databaseConnection = new DatabaseConnection(createTemporaryDatabaseUrl());

        try(Connection connection= databaseConnection.getConnection();
            Statement statement = connection.createStatement()){
                statement.executeUpdate("INSERT INTO users (username) VALUES ('esther')");
                assertThrows(SQLException.class, () ->
                    statement.executeUpdate(
                        """
                        INSERT INTO listed_items
                        (owner_id, item_name, description, cost_per_day, status)
                        VALUES (1, 'Laptop', 'HP laptop', 10, 'pending')
                        """
                    )
                );
            }

    }   

}