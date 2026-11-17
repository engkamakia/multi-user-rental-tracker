package com.rentaltracker.infrastructure;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseSchemaTest {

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

    private void insertValidUserAndItem(Statement statement) throws SQLException {
        statement.executeUpdate(
                "INSERT INTO users (id, username) VALUES (1, 'esther')"
        );

        statement.executeUpdate("""
                INSERT INTO listed_items
                (item_id, owner_id, item_name, description, cost_per_day, status)
                VALUES (1, 1, 'Laptop', 'HP laptop', 10, 'available')
                """);
    }

    @Test
    void shouldCreateAllRequiredTables() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type = 'table'")) {

            Set<String> tableNames = new HashSet<>();

            while (resultSet.next()) {
                tableNames.add(resultSet.getString("name"));
            }

            assertEquals(
                    Set.of("users", "listed_items", "rentals"),
                    tableNames
            );
        }
    }

    @Test
    void shouldRejectDuplicateUsernames() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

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
                    statement.executeUpdate("INSERT INTO users DEFAULT VALUES")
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
                    statement.executeUpdate("""
                            INSERT INTO listed_items
                            (owner_id, item_name, description, cost_per_day, status)
                            VALUES (999, 'Ladder', 'Aluminium ladder', 5, 'available')
                            """)
            );
        }
    }

    @Test
    void shouldRejectInvalidItemStatus() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "INSERT INTO users (username) VALUES ('esther')"
            );

            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO listed_items
                            (owner_id, item_name, description, cost_per_day, status)
                            VALUES (1, 'Laptop', 'HP laptop', 10, 'pending')
                            """)
            );
        }
    }

    @Test
    void shouldRejectItemWithMissingRequiredFields() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "INSERT INTO users (id, username) VALUES (1, 'esther')"
            );

            // Missing owner_id
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO listed_items
                            (item_name, description, cost_per_day, status)
                            VALUES ('Laptop', 'HP laptop', 10, 'available')
                            """)
            );

            // Missing item_name
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO listed_items
                            (owner_id, description, cost_per_day, status)
                            VALUES (1, 'HP laptop', 10, 'available')
                            """)
            );

            // Missing description
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO listed_items
                            (owner_id, item_name, cost_per_day, status)
                            VALUES (1, 'Laptop', 10, 'available')
                            """)
            );

            // Missing cost_per_day
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO listed_items
                            (owner_id, item_name, description, status)
                            VALUES (1, 'Laptop', 'HP laptop', 'available')
                            """)
            );

            // Missing status
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO listed_items
                            (owner_id, item_name, description, cost_per_day)
                            VALUES (1, 'Laptop', 'HP laptop', 10)
                            """)
            );
        }
    }

    @Test
    void shouldRejectRentalWithNonexistentItem() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "INSERT INTO users (id, username) VALUES (1, 'esther')"
            );

            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO rentals
                            (item_id, renter_id, start_time, end_time, status)
                            VALUES (999, 1, '2026-11-11 10:00',
                                    '2026-11-12 10:00', 'active')
                            """)
            );
        }
    }

    @Test
    void shouldRejectRentalWithNonexistentRenter() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            insertValidUserAndItem(statement);

            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO rentals
                            (item_id, renter_id, start_time, end_time, status)
                            VALUES (1, 999, '2026-11-14 10:00',
                                    '2026-11-15 10:00', 'active')
                            """)
            );
        }
    }

    @Test
    void shouldRejectInvalidRentalStatus() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            insertValidUserAndItem(statement);

            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO rentals
                            (item_id, renter_id, start_time, end_time, status)
                            VALUES (1, 1, '2026-11-14 10:00',
                                    '2026-11-15 10:00', 'pending')
                            """)
            );
        }
    }

    @Test
    void shouldRejectRentalWithMissingRequiredFields() throws SQLException, IOException {
        DatabaseConnection databaseConnection =
                new DatabaseConnection(createTemporaryDatabaseUrl());

        try (Connection connection = databaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            insertValidUserAndItem(statement);

            // Missing item_id
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO rentals
                            (renter_id, start_time, end_time, status)
                            VALUES (1, '2026-11-14 10:00',
                                    '2026-11-15 10:00', 'active')
                            """)
            );

            // Missing renter_id
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO rentals
                            (item_id, start_time, end_time, status)
                            VALUES (1, '2026-11-14 10:00',
                                    '2026-11-15 10:00', 'active')
                            """)
            );

            // Missing start_time
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO rentals
                            (item_id, renter_id, end_time, status)
                            VALUES (1, 1, '2026-11-15 10:00', 'active')
                            """)
            );

            // Missing end_time
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO rentals
                            (item_id, renter_id, start_time, status)
                            VALUES (1, 1, '2026-11-14 10:00', 'active')
                            """)
            );

            // Missing status
            assertThrows(SQLException.class, () ->
                    statement.executeUpdate("""
                            INSERT INTO rentals
                            (item_id, renter_id, start_time, end_time)
                            VALUES (1, 1, '2026-11-14 10:00',
                                    '2026-11-15 10:00')
                            """)
            );
        }
    }
}
