package com.rentaltracker.validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserValidatorTest {

    private UserValidator userValidator;

    @BeforeEach
    void setUp() {
        userValidator = new UserValidator();
    }

    @Test
    void shouldAcceptValidRegistrationDetails() {
        assertDoesNotThrow(() ->
                userValidator.validateRegistration("george", "password123"));
    }

    @Test
    void shouldRejectNullUsername() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userValidator.validateRegistration(null, "password123"));

        assertEquals("Username cannot be empty.", exception.getMessage());
    }

    @Test
    void shouldRejectBlankUsername() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userValidator.validateRegistration("   ", "password123"));

        assertEquals("Username cannot be empty.", exception.getMessage());
    }

    @Test
    void shouldRejectNullPassword() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userValidator.validateRegistration("george", null));

        assertEquals("Password cannot be empty.", exception.getMessage());
    }

    @Test
    void shouldRejectBlankPassword() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userValidator.validateRegistration("george", "   "));

        assertEquals("Password cannot be empty.", exception.getMessage());
    }

    @Test
    void shouldAcceptValidLoginCredentials() {
        assertTrue(userValidator.hasValidLoginCredentials("george", "password123"));
    }

    @Test
    void shouldRejectInvalidLoginCredentials() {
        assertFalse(userValidator.hasValidLoginCredentials("", "password123"));
        assertFalse(userValidator.hasValidLoginCredentials("george", ""));
        assertFalse(userValidator.hasValidLoginCredentials(null, "password123"));
        assertFalse(userValidator.hasValidLoginCredentials("george", null));
        assertFalse(userValidator.hasValidLoginCredentials("   ", "password123"));
        assertFalse(userValidator.hasValidLoginCredentials("george", "   "));
    }
}
