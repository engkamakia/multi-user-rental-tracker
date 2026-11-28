
package com.rentaltracker.infrastructure;

import com.rentaltracker.exception.DatabaseConnectionException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldThrowDatabaseConnectionExceptionWhenConnectionFails() {

        DatabaseConnection databaseConnection =
                new DatabaseConnection("jdbc:invalid:test");

        assertThrows(
                DatabaseConnectionException.class,
                databaseConnection::connect
        );
    }

    @Test
    void shouldConnectSuccessfullyAndEnableForeignKeys() throws Exception {

        String databaseUrl = "jdbc:sqlite:"
                + tempDir.resolve("test.db").toAbsolutePath();

        DatabaseConnection databaseConnection =
                new DatabaseConnection(databaseUrl);

        try (Connection connection = databaseConnection.connect();
                Statement statement = connection.createStatement();
                ResultSet resultSet =
                        statement.executeQuery("PRAGMA foreign_keys")) {

            assertTrue(connection.isValid(2));

            assertTrue(resultSet.next());

            assertEquals(1, resultSet.getInt(1));
        }
    }
}
