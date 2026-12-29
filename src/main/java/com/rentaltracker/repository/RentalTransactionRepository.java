
package com.rentaltracker.repository;

import java.sql.Connection;
import java.sql.SQLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.domain.Rental;
import com.rentaltracker.infrastructure.DatabaseConnection;

public class RentalTransactionRepository {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(RentalTransactionRepository.class);

    private final DatabaseConnection databaseConnection;
    private final RentalRepository rentalRepository;
    private final ItemRepository itemRepository;

    public RentalTransactionRepository(
            DatabaseConnection databaseConnection,
            RentalRepository rentalRepository,
            ItemRepository itemRepository) {

        this.databaseConnection = databaseConnection;
        this.rentalRepository = rentalRepository;
        this.itemRepository = itemRepository;
    }

    public int createRental(Rental rental, int itemId)
            throws SQLException {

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
                rollback(connection, e);

                LOGGER.atError()
                        .addKeyValue("event", "RENTAL_TRANSACTION_FAILED")
                        .addKeyValue("itemId", itemId)
                        .addKeyValue("renterId", rental.getRenterId())
                        .setCause(e)
                        .log("Failed to create rental.");

                throw e;
            }
        }
    }

    public void confirmReturn(
            int rentalId,
            int itemId,
            ItemStatus currentItemStatus) throws SQLException {

        try (Connection connection = databaseConnection.connect()) {

            connection.setAutoCommit(false);

            try {
                rentalRepository.closeRental(connection, rentalId);

                if (currentItemStatus == ItemStatus.RENTED) {
                    itemRepository.updateStatus(
                            connection,
                            itemId,
                            ItemStatus.AVAILABLE
                    );
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);

                LOGGER.atError()
                        .addKeyValue("event", "RETURN_TRANSACTION_FAILED")
                        .addKeyValue("rentalId", rentalId)
                        .log("Failed to confirm item return.");

                throw e;
            }
        }
    }

    private void rollback(Connection connection, Exception originalException) {

        try {
            connection.rollback();

        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);

            LOGGER.atError()
                    .addKeyValue("event", "TRANSACTION_ROLLBACK_FAILED")
                    .setCause(rollbackException)
                    .log("Failed to roll back database transaction.");
        }
    }
}
