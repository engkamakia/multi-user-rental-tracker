
package com.rentaltracker.infrastructure;

import com.rentaltracker.exception.DatabaseConnectionException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;


import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;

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


    @Test
void shouldLogSuccessfulDatabaseConnection() throws Exception {

    Logger logger = (Logger) LoggerFactory.getLogger(
            DatabaseConnection.class
    );

    ListAppender<ILoggingEvent> listAppender =
            new ListAppender<>();

    listAppender.start();
    logger.addAppender(listAppender);

    try {
        String databaseUrl = "jdbc:sqlite:"
                + tempDir.resolve("logging-test.db").toAbsolutePath();

        DatabaseConnection databaseConnection =
                new DatabaseConnection(databaseUrl);

        try (Connection connection = databaseConnection.connect()) {
            assertTrue(connection.isValid(2));
        }

        assertTrue(
                listAppender.list.stream()
                        .anyMatch(event ->
                                event.getFormattedMessage()
                                        .contains("Database connection established.")
                        )
        );

        assertTrue(
                listAppender.list.stream()
                        .anyMatch(event ->
                                event.getKeyValuePairs().stream()
                                        .anyMatch(pair ->
                                                pair.key.equals("event")
                                                        && pair.value.equals(
                                                                "DATABASE_CONNECTION_OPENED"
                                                        )
                                        )
                        )
        );

        assertTrue(
        listAppender.list.stream()
                .anyMatch(event ->
                        event.getLevel().toString().equals("INFO")
                                && event.getKeyValuePairs().stream()
                                        .anyMatch(pair ->
                                                pair.key.equals("event")
                                                        && pair.value.equals(
                                                                "DATABASE_CONNECTION_CLOSED"
                                                        )
                                        )
                ),
        "Expected database connection closure to be logged at INFO level."
);

    } finally {
        logger.detachAppender(listAppender);
        listAppender.stop();
    }
}

@Test
void shouldLogFailedDatabaseConnection() {

    Logger logger = (Logger) LoggerFactory.getLogger(
            DatabaseConnection.class
    );

    ListAppender<ILoggingEvent> listAppender =
            new ListAppender<>();

    listAppender.start();
    logger.addAppender(listAppender);

    try {
        DatabaseConnection databaseConnection =
                new DatabaseConnection("jdbc:invalid:test");

        assertThrows(
                DatabaseConnectionException.class,
                databaseConnection::connect
        );

        assertTrue(
                listAppender.list.stream()
                        .anyMatch(event ->
                                event.getLevel()
                                        .toString()
                                        .equals("ERROR")
                        )
        );

        assertTrue(
                listAppender.list.stream()
                        .anyMatch(event ->
                                event.getKeyValuePairs().stream()
                                        .anyMatch(pair ->
                                                pair.key.equals("event")
                                                        && pair.value.equals(
                                                                "DATABASE_CONNECTION_FAILED"
                                                        )
                                        )
                        )
        );

    } finally {
        logger.detachAppender(listAppender);
        listAppender.stop();
    }
}
}
