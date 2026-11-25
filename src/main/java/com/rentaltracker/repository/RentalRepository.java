package com.rentaltracker.repository;

import com.rentaltracker.infrastructure.DatabaseConnection;

import com.rentaltracker.domain.Rental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.rentaltracker.domain.RentalStatus;
import java.sql.ResultSet;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

import com.rentaltracker.domain.RentalDetails;

public class RentalRepository {

    private final DatabaseConnection databaseConnection;

    public RentalRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public int save(Rental rental) throws SQLException {

        String sql = """
                INSERT INTO rentals
                (item_id, renter_id, start_time, due_date, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(
                        sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, rental.getItemId());
            statement.setInt(2, rental.getRenterId());
            statement.setString(3, rental.getStartTime().toString());
            statement.setString(4, rental.getDueDate().toString());
            statement.setString(5, rental.getStatus().name());

            statement.executeUpdate();

            try (java.sql.ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to save rental: no ID was generated.");
    }

    public Rental findById(int id) throws SQLException {

        String sql = "SELECT * FROM rentals WHERE rental_id = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    int rentalId = resultSet.getInt("rental_id");
                    int itemId = resultSet.getInt("item_id");
                    int renterId = resultSet.getInt("renter_id");

                    LocalDateTime startTime = LocalDateTime.parse(
                            resultSet.getString("start_time"));

                    LocalDateTime dueDate = LocalDateTime.parse(
                            resultSet.getString("due_date"));

                    String returnedAtText = resultSet.getString("returned_at");

                    LocalDateTime returnedAt = returnedAtText == null
                            ? null
                            : LocalDateTime.parse(returnedAtText);

                    RentalStatus status = RentalStatus.valueOf(
                            resultSet.getString("status"));

                    return new Rental(
                            rentalId,
                            itemId,
                            renterId,
                            startTime,
                            dueDate,
                            returnedAt,
                            status);
                }
            }
        }

        return null;
    }

    public Rental findActiveByItemId(int itemId) throws SQLException {

        String sql = """
                SELECT * FROM rentals
                WHERE item_id = ? AND status = 'ACTIVE'
                """;

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, itemId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    int rentalId = resultSet.getInt("rental_id");
                    int renterId = resultSet.getInt("renter_id");

                    LocalDateTime startTime = LocalDateTime.parse(
                            resultSet.getString("start_time"));

                    LocalDateTime dueDate = LocalDateTime.parse(
                            resultSet.getString("due_date"));

                    String returnedAtText = resultSet.getString("returned_at");

                    LocalDateTime returnedAt = returnedAtText == null
                            ? null
                            : LocalDateTime.parse(returnedAtText);

                    RentalStatus status = RentalStatus.valueOf(
                            resultSet.getString("status"));

                    return new Rental(
                            rentalId,
                            itemId,
                            renterId,
                            startTime,
                            dueDate,
                            returnedAt,
                            status);
                }
            }
        }

        return null;
    }

    public void closeRental(int rentalId) throws SQLException {

        String sql = """
                UPDATE rentals
                SET status = 'CLOSED',
                    returned_at = ?
                WHERE rental_id = ?
                AND status = 'ACTIVE'
                """;

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, LocalDateTime.now().toString());
            statement.setInt(2, rentalId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {
                throw new SQLException("Active rental not found with ID: " + rentalId);
            }
        }
    }

    public List<Rental> findAllActiveByOwnerId(int ownerId) throws SQLException {

        String sql = """
                            SELECT rentals.*
                            FROM rentals
                            JOIN listed_items
                                ON rentals.item_id = listed_items.item_id
                           WHERE listed_items.owner_id = ?
                AND rentals.status = 'ACTIVE'
                ORDER BY rentals.due_date ASC
                            """;

        List<Rental> rentals = new ArrayList<>();

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ownerId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    int id = resultSet.getInt("rental_id");
                    int itemId = resultSet.getInt("item_id");
                    int renterId = resultSet.getInt("renter_id");

                    String startTimeText = resultSet.getString("start_time");
                    LocalDateTime startTime = LocalDateTime.parse(startTimeText);

                    String dueDateText = resultSet.getString("due_date");
                    LocalDateTime dueDate = LocalDateTime.parse(dueDateText);

                    String returnedAtText = resultSet.getString("returned_at");

                    LocalDateTime returnedAt = returnedAtText == null
                            ? null
                            : LocalDateTime.parse(returnedAtText);

                    RentalStatus status = RentalStatus.valueOf(
                            resultSet.getString("status"));

                    Rental rental = new Rental(
                            id, itemId, renterId,
                            startTime, dueDate, returnedAt, status);

                    rentals.add(rental);
                }
            }
        }

        return rentals;
    }

    public List<RentalDetails> findAllActiveRentalDetailsByOwnerId(int ownerId)
            throws SQLException {

        String sql = """
                SELECT
                    rentals.rental_id,
                    listed_items.item_name,
                    users.username,
                    rentals.due_date,
                    rentals.status
                FROM rentals
                JOIN listed_items
                    ON rentals.item_id = listed_items.item_id
                JOIN users
                    ON rentals.renter_id = users.id
                WHERE listed_items.owner_id = ?
                AND rentals.status = 'ACTIVE'
                ORDER BY rentals.due_date ASC
                """;

        List<RentalDetails> rentalDetailsList = new ArrayList<>();

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ownerId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    int rentalId = resultSet.getInt("rental_id");

                    String itemName = resultSet.getString("item_name");

                    String renterUsername = resultSet.getString("username");

                    String dueDateText = resultSet.getString("due_date");

                    LocalDateTime dueDate = LocalDateTime.parse(dueDateText);

                    RentalStatus status = RentalStatus.valueOf(
                            resultSet.getString("status"));

                    RentalDetails rentalDetails = new RentalDetails(
                            rentalId,
                            itemName,
                            renterUsername,
                            dueDate,
                            status);

                    rentalDetailsList.add(rentalDetails);
                }

            }
        }

        return rentalDetailsList;
    }
}