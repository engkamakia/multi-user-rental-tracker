package com.rentaltracker.infrastructure;

import com.rentaltracker.exception.DatabaseConnectionException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void shouldThrowDatabaseConnectionExceptionWhenConnectionFails() {

        DatabaseConnection databaseConnection =
                new DatabaseConnection("jdbc:invalid:test");

        assertThrows(
                DatabaseConnectionException.class,
                databaseConnection::connect
        );
    }
}