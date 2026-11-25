package com.rentaltracker.exception;

public class DatabaseConstraintException extends RuntimeException {

    public DatabaseConstraintException(String message, Throwable cause) {
        super(message, cause);
    }
}