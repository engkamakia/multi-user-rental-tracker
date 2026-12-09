
package com.rentaltracker.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.domain.Rental;
import com.rentaltracker.domain.RentalDetails;
import com.rentaltracker.domain.RentalStatus;
import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.UserRepository;

public class RentalService {

    private final RentalRepository rentalRepository;
    private final ItemRepository itemRepository;
    private final DatabaseConnection databaseConnection;
    private final UserRepository userRepository;

    public RentalService(
            DatabaseConnection databaseConnection,
            RentalRepository rentalRepository,
            ItemRepository itemRepository,
            UserRepository userRepository) {

        this.databaseConnection = databaseConnection;
        this.rentalRepository = rentalRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    // Rent an available item belonging to another user.
    public int rentItem(
            int itemId,
            int renterId,
            int rentalDays) throws SQLException {

        Item item = itemRepository.findById(itemId);

        if (item == null) {
            throw new IllegalArgumentException("Item does not exist.");
        }

        if (item.getOwnerId() == renterId) {
            throw new IllegalArgumentException(
                    "You cannot rent your own item.");
        }

        if (item.getStatus() != ItemStatus.AVAILABLE) {
            throw new IllegalArgumentException(
                    "This item is not available for rent.");
        }

        if (rentalDays <= 0) {
            throw new IllegalArgumentException(
                    "Rental duration must be greater than zero.");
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

        // Save the rental and update the item in one transaction.
        try (Connection connection = databaseConnection.connect()) {

            connection.setAutoCommit(false);

            try {
                int rentalId = rentalRepository.save(connection, rental);

                itemRepository.updateStatus(
                        connection,
                        itemId,
                        ItemStatus.RENTED
                );

                connection.commit();

                return rentalId;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Only the owner of the item can confirm its return.
    public void returnItem(int rentalId, int ownerId) throws SQLException {

        Rental rental = rentalRepository.findById(rentalId);

        if (rental == null) {
            throw new IllegalArgumentException("Rental does not exist.");
        }

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "This rental has already been closed.");
        }

        Item item = itemRepository.findById(rental.getItemId());

        if (item == null) {
            throw new IllegalArgumentException(
                    "The item associated with this rental does not exist.");
        }

        // Check ownership before changing anything in the database.
        if (item.getOwnerId() != ownerId) {
            throw new IllegalArgumentException(
                    "You cannot confirm the return of another owner's item.");
        }

        // Close the rental and update the item in one transaction.
        try (Connection connection = databaseConnection.connect()) {

            connection.setAutoCommit(false);

            try {
                rentalRepository.closeRental(connection, rentalId);

                // Make the item available again if it was rented.
                // An item that was delisted remains unlisted.
                if (item.getStatus() == ItemStatus.RENTED) {
                    itemRepository.updateStatus(
                            connection,
                            item.getId(),
                            ItemStatus.AVAILABLE
                    );
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Get active rentals for items owned by a user.
    public List<RentalDetails> getActiveRentals(int ownerId)
            throws SQLException {

        return rentalRepository
                .findAllActiveRentalDetailsByOwnerId(ownerId);
    }
}
