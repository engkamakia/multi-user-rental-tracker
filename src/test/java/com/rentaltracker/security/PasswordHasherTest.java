package com.rentaltracker.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    private final PasswordHasher passwordHasher = new PasswordHasher();

    @Test
    void shouldHashPassword() {
        String password = "MySecurePassword123";

        String hashedPassword = passwordHasher.hashPassword(password);

        assertNotNull(hashedPassword);
        assertNotEquals(password, hashedPassword);
    }

    @Test
    void shouldVerifyCorrectPassword() {
        String password = "MySecurePassword123";

        String hashedPassword = passwordHasher.hashPassword(password);

        assertTrue(passwordHasher.verifyPassword(password, hashedPassword));
    }

    @Test
    void shouldRejectIncorrectPassword() {
        String password = "MySecurePassword123";

        String hashedPassword = passwordHasher.hashPassword(password);

        assertFalse(passwordHasher.verifyPassword("WrongPassword123", hashedPassword));
    }
}