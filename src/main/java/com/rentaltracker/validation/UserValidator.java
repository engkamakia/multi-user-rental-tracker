package com.rentaltracker.validation;

public class UserValidator {

    public void validateRegistration(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
    }

    public boolean hasValidLoginCredentials(String username, String password) {
        return username != null && !username.isBlank()
                && password != null && !password.isBlank();
    }
}
