
package com.rentaltracker.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.domain.Rental;
import com.rentaltracker.domain.RentalDetails;
import com.rentaltracker.domain.RentalStatus;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.RentalTransactionRepository;
import com.rentaltracker.validation.RentalValidator;

public class RentalService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(RentalService.class);

    private final RentalRepository rentalRepository;
    private final ItemRepository itemRepository;
    private final RentalTransactionRepository rentalTransactionRepository;
    private final RentalValidator rentalValidator;

    public RentalService(
            RentalRepository rentalRepository,
            ItemRepository itemRepository,
            RentalTransactionRepository rentalTransactionRepository) {

        this.rentalRepository = rentalRepository;
        this.itemRepository = itemRepository;
        this.rentalTransactionRepository = rentalTransactionRepository;
        this.rentalValidator = new RentalValidator();
    }

    // Rent an available item belonging to another user.
    public int rentItem(
            int itemId,
            int renterId,
            int rentalDays) throws SQLException {

        Item item = itemRepository.findById(itemId);

        if (item == null) {
            throw validationError(
                    "RENTAL_VALIDATION_FAILED",
                    "Item does not exist.",
                    itemId,
                    renterId);
        }

        if (item.getOwnerId() == renterId) {
            throw validationError(
                    "RENTAL_OWNERSHIP_VIOLATION",
                    "You cannot rent your own item.",
                    itemId,
                    renterId);
        }

        if (item.getStatus() != ItemStatus.AVAILABLE) {
            throw validationError(
                    "RENTAL_VALIDATION_FAILED",
                    "This item is not available for rent.",
                    itemId,
                    renterId);
        }

        try {
            rentalValidator.validate(rentalDays);
        } catch (IllegalArgumentException e) {
            throw validationError(
                    "RENTAL_VALIDATION_FAILED",
                    e.getMessage(),
                    itemId,
                    renterId);
        }

        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime dueDate = startTime.plusDays(rentalDays);

        Rental rental = new Rental(
                0,
                itemId,
                renterId,
                startTime,
                dueDate,
                null,
                RentalStatus.ACTIVE
        );

        int rentalId = rentalTransactionRepository.createRental(
                rental,
                itemId
        );

        LOGGER.atInfo()
                .addKeyValue("event", "RENTAL_CREATED")
                .addKeyValue("rentalId", rentalId)
                .addKeyValue("itemId", itemId)
                .addKeyValue("renterId", renterId)
                .addKeyValue("rentalDays", rentalDays)
                .log("Rental created successfully.");

        return rentalId;
    }

    // Only the owner of the item can confirm its return.
    public void returnItem(int rentalId, int ownerId) throws SQLException {

        Rental rental = rentalRepository.findById(rentalId);

        if (rental == null) {
            throw validationError(
                    "RETURN_VALIDATION_FAILED",
                    "Rental does not exist.",
                    rentalId,
                    ownerId);
        }

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw validationError(
                    "RETURN_VALIDATION_FAILED",
                    "This rental has already been closed.",
                    rentalId,
                    ownerId);
        }

        Item item = itemRepository.findById(rental.getItemId());

        if (item == null) {
            throw validationError(
                    "RETURN_VALIDATION_FAILED",
                    "The item associated with this rental does not exist.",
                    rentalId,
                    ownerId);
        }

        // Check ownership before changing anything in the database.
        if (item.getOwnerId() != ownerId) {
            throw validationError(
                    "RETURN_OWNERSHIP_VIOLATION",
                    "You cannot confirm the return of another owner's item.",
                    rentalId,
                    ownerId);
        }

        // Close the rental and update the item in one transaction.
        rentalTransactionRepository.confirmReturn(
                rentalId,
                item.getId(),
                item.getStatus()
        );

        LOGGER.atInfo()
                .addKeyValue("event", "RETURN_CONFIRMED")
                .addKeyValue("rentalId", rentalId)
                .addKeyValue("itemId", item.getId())
                .addKeyValue("ownerId", ownerId)
                .log("Item return confirmed successfully.");
    }

    // Get active rentals for items owned by a user.
    public List<RentalDetails> getActiveRentals(int ownerId)
            throws SQLException {

        return rentalRepository
                .findAllActiveRentalDetailsByOwnerId(ownerId);
    }

    // Log rejected rental and return operations.
    private IllegalArgumentException validationError(
            String event,
            String message,
            int recordId,
            int userId) {

        LOGGER.atWarn()
                .addKeyValue("event", event)
                .addKeyValue("recordId", recordId)
                .addKeyValue("userId", userId)
                .addKeyValue("reason", message)
                .log("Rental operation rejected.");

        return new IllegalArgumentException(message);
    }
}
