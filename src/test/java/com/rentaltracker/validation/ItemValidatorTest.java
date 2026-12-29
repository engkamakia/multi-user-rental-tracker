package com.rentaltracker.validation;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ItemValidatorTest {

    private ItemValidator itemValidator;

    @BeforeEach
    void setUp() {
        itemValidator = new ItemValidator();
    }

    @Test
    void shouldAcceptValidItemDetails() {
        assertDoesNotThrow(() -> itemValidator.validate("Ladder", 500.0));
    }

    @Test
    void shouldRejectNullItemName() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> itemValidator.validate(null, 500.0));

        assertEquals("Item name is required.", exception.getMessage());
    }

    @Test
    void shouldRejectBlankItemName() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> itemValidator.validate("   ", 500.0));

        assertEquals("Item name is required.", exception.getMessage());
    }

    @Test
    void shouldRejectZeroCost() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> itemValidator.validate("Ladder", 0));

        assertEquals("Cost per day must be greater than zero.", exception.getMessage());
    }

    @Test
    void shouldRejectNegativeCost() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> itemValidator.validate("Ladder", -100));

        assertEquals("Cost per day must be greater than zero.", exception.getMessage());
    }

    @Test
    void shouldRejectNaNCost() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> itemValidator.validate("Ladder", Double.NaN));

        assertEquals("Cost per day must be greater than zero.", exception.getMessage());
    }

    @Test
    void shouldRejectPositiveInfinityCost() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> itemValidator.validate("Ladder", Double.POSITIVE_INFINITY));

        assertEquals("Cost per day must be greater than zero.", exception.getMessage());
    }

    @Test
    void shouldRejectNegativeInfinityCost() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> itemValidator.validate("Ladder", Double.NEGATIVE_INFINITY));

        assertEquals("Cost per day must be greater than zero.", exception.getMessage());
    }
}
