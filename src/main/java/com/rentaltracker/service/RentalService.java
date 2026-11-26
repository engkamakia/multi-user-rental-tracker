package com.rentaltracker.service;

import com.rentaltracker.repository.RentalRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.ItemRepository;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.domain.Rental;
import com.rentaltracker.domain.RentalStatus;
import java.time.LocalDateTime;

public class RentalService {

    private final RentalRepository rentalRepository;
    private final ItemRepository itemRepository;
    private final DatabaseConnection databaseConnection;

    public RentalService(
            DatabaseConnection databaseConnection,
            RentalRepository rentalRepository,
            ItemRepository itemRepository) {
        this.databaseConnection = databaseConnection;
        this.rentalRepository = rentalRepository;
        this.itemRepository = itemRepository;
    }

    public int rentItem(
            int itemId,
            int ownerId,
            int renterId,
            int rentalDays) throws SQLException {

        // Find the item
        Item item = itemRepository.findById(itemId);

        // Check whether the item exists
        if (item == null) {
            throw new IllegalArgumentException("Item does not exist.");
        }

        // Check whether the item belongs to this owner
        if (item.getOwnerId() != ownerId) {
            throw new IllegalArgumentException(
                    "You cannot rent an item belonging to another owner.");
        }

        // Check whether the item is available
        if (item.getStatus() != ItemStatus.AVAILABLE) {
            throw new IllegalArgumentException(
                    "This item is not available for rent.");
        }

        // Check rental duration
        if (rentalDays <= 0) {
            throw new IllegalArgumentException(
                    "Rental duration must be greater than zero.");
        }

        // Calculate rental dates
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime dueDate = startTime.plusDays(rentalDays);

        // Create rental record
        Rental rental = new Rental(
                0,
                itemId,
                renterId,
                startTime,
                dueDate,
                null,
                RentalStatus.ACTIVE);

        // Start database transaction
        try (Connection connection = databaseConnection.connect()) {

            connection.setAutoCommit(false);

            try {
                int rentalId = rentalRepository.save(connection, rental);

                itemRepository.updateStatus(
                        connection,
                        itemId,
                        ItemStatus.RENTED);

                connection.commit();

                return rentalId;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}