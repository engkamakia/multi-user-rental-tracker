
package com.rentaltracker.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionTest {

    @Test
    void shouldCreateDataMappingException() {

        RuntimeException cause =
                new RuntimeException("Mapping failed");

        DataMappingException exception =
                new DataMappingException("Could not map data", cause);

        assertEquals("Could not map data", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void shouldCreateDatabaseConnectionException() {

        RuntimeException cause =
                new RuntimeException("Connection failed");

        DatabaseConnectionException exception =
                new DatabaseConnectionException(
                        "Could not connect to database", cause);

        assertEquals(
                "Could not connect to database",
                exception.getMessage());

        assertEquals(cause, exception.getCause());
    }

    @Test
    void shouldCreateDatabaseConstraintException() {

        RuntimeException cause =
                new RuntimeException("Constraint failed");

        DatabaseConstraintException exception =
                new DatabaseConstraintException(
                        "Database constraint violated", cause);

        assertEquals(
                "Database constraint violated",
                exception.getMessage());

        assertEquals(cause, exception.getCause());
    }

    @Test
    void shouldCreateDatabaseOperationException() {

        RuntimeException cause =
                new RuntimeException("Operation failed");

        DatabaseOperationException exception =
                new DatabaseOperationException(
                        "Database operation failed", cause);

        assertEquals(
                "Database operation failed",
                exception.getMessage());

        assertEquals(cause, exception.getCause());
    }

    @Test
    void shouldCreateRecordNotFoundException() {

        RecordNotFoundException exception =
                new RecordNotFoundException("Record not found");

        assertEquals("Record not found", exception.getMessage());
        assertNull(exception.getCause());
    }
}
