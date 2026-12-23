package com.rentaltracker.validation;

public class RentalValidator {

    public void validate(int rentalDays) {
        if (rentalDays <= 0) {
            throw new IllegalArgumentException(
                    "Rental duration must be greater than zero."
            );
        }
    }
}
