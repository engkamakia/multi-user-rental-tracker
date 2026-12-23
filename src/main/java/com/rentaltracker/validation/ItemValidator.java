package com.rentaltracker.validation;

public class ItemValidator {

    public void validate(String name, double costPerDay) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }

        if (!Double.isFinite(costPerDay) || costPerDay <= 0) {
            throw new IllegalArgumentException(
                    "Cost per day must be greater than zero."
            );
        }
    }
}
