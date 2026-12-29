package com.rentaltracker.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RentalValidatorTest {

    private RentalValidator rentalValidator;

    @BeforeEach
    void setUp() {
        rentalValidator = new RentalValidator();
    }

    @Test
    void shouldAcceptPositiveRentalDuration() {
        assertDoesNotThrow(() -> rentalValidator.validate(5));
    }

    @Test
    void shouldAcceptOneDayRentalDuration() {
        assertDoesNotThrow(() -> rentalValidator.validate(1));
    }

    @Test
    void shouldRejectZeroRentalDuration() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> rentalValidator.validate(0));

        assertEquals(
                "Rental duration must be greater than zero.",
                exception.getMessage());
    }

    @Test
    void shouldRejectNegativeRentalDuration() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> rentalValidator.validate(-5));

        assertEquals(
                "Rental duration must be greater than zero.",
                exception.getMessage());
    }
}
