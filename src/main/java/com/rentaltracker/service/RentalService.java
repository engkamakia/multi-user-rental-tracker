package com.rentaltracker.service;

import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.UserRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.ItemRepository;

import com.rentaltracker.domain.User;
import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.domain.Rental;
import com.rentaltracker.domain.RentalStatus;
import java.time.LocalDateTime;

import com.rentaltracker.domain.RentalDetails;
import java.util.List;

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

    public int rentItem(
            int itemId,
            int ownerId,
            String renterUsername,
            int rentalDays) throws SQLException {

        // Find the item
        Item item = itemRepository.findById(itemId);

        if (item == null) {
            throw new IllegalArgumentException("Item does not exist.");
        }

        if (item.getOwnerId() != ownerId) {
            throw new IllegalArgumentException(
                    "You cannot rent another owner's item.");
        }

        if (item.getStatus() != ItemStatus.AVAILABLE) {
            throw new IllegalArgumentException(
                    "This item is not available for rent.");
        }

        if (rentalDays <= 0) {
            throw new IllegalArgumentException(
                    "Rental duration must be greater than zero.");
        }

        // Find or create the renter
        User renter = userRepository.findByUsername(renterUsername);

        if (renter == null) {
            userRepository.save(new User(0, renterUsername, null));
            renter = userRepository.findByUsername(renterUsername);
        }

        // Calculate rental dates
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime dueDate = startTime.plusDays(rentalDays);

        Rental rental = new Rental(
                0,
                itemId,
                renter.getId(),
                startTime,
                dueDate,
                null,
                RentalStatus.ACTIVE);

        // Save rental and update item together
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

    public void returnItem(int rentalId) throws SQLException {

        Rental rental = rentalRepository.findById(rentalId);

        if (rental == null) {
            throw new IllegalArgumentException("Rental does not exist.");
        }

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new IllegalArgumentException(
                    "This rental has already been closed.");
        }

        Item item = itemRepository.findById(rental.getItemId());

        try (Connection connection = databaseConnection.connect()) {

            connection.setAutoCommit(false);

            try {
                rentalRepository.closeRental(connection, rentalId);

                // Keep the item unlisted if it was delisted while rented.
                if (item.getStatus() == ItemStatus.RENTED) {
                    itemRepository.updateStatus(
                            connection,
                            item.getId(),
                            ItemStatus.AVAILABLE);
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<RentalDetails> getActiveRentals(int ownerId) throws SQLException {
        return rentalRepository.findAllActiveRentalDetailsByOwnerId(ownerId);
    }
}