
package com.rentaltracker.repository;

import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.domain.Rental;
import com.rentaltracker.domain.RentalStatus;
import com.rentaltracker.domain.RentalDetails;
import com.rentaltracker.exception.DataMappingException;
import com.rentaltracker.exception.DatabaseConstraintException;
import com.rentaltracker.exception.DatabaseOperationException;
import com.rentaltracker.exception.RecordNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import java.util.ArrayList;
import java.util.List;

public class RentalRepository {

    private final DatabaseConnection databaseConnection;

    public RentalRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public int save(Rental rental) {

        String sql = """
                INSERT INTO rentals
                (item_id, renter_id, start_time, due_date, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, rental.getItemId());
            statement.setInt(2, rental.getRenterId());
            statement.setString(3, rental.getStartTime().toString());
            statement.setString(4, rental.getDueDate().toString());
            statement.setString(5, rental.getStatus().name());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 19) {
                throw new DatabaseConstraintException(
                        "Cannot save rental because the item or renter does not exist, or a database constraint was violated.",
                        e);
            }

            throw new DatabaseOperationException(
                    "Failed to save rental.",
                    e);
        }

        throw new DatabaseOperationException(
                "Failed to save rental: no ID was generated.",
                new SQLException("No generated ID was returned."));
    }

    public int save(Connection connection, Rental rental)
            throws SQLException {

        String sql = """
                INSERT INTO rentals
                (item_id, renter_id, start_time, due_date, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, rental.getItemId());
            statement.setInt(2, rental.getRenterId());
            statement.setString(3, rental.getStartTime().toString());
            statement.setString(4, rental.getDueDate().toString());
            statement.setString(5, rental.getStatus().name());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to save rental: no ID was generated.");
    }

    public Rental findById(int id) {

        String sql = "SELECT * FROM rentals WHERE rental_id = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    int rentalId = resultSet.getInt("rental_id");
                    int itemId = resultSet.getInt("item_id");
                    int renterId = resultSet.getInt("renter_id");

                    LocalDateTime startTime;

                    try {
                        startTime = LocalDateTime.parse(
                                resultSet.getString("start_time"));
                    } catch (DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid rental start time in database.",
                                e);
                    }

                    LocalDateTime dueDate;

                    try {
                        dueDate = LocalDateTime.parse(
                                resultSet.getString("due_date"));
                    } catch (DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid rental due date in database.",
                                e);
                    }

                    String returnedAtText = resultSet.getString("returned_at");

                    LocalDateTime returnedAt = null;

                    if (returnedAtText != null) {
                        try {
                            returnedAt = LocalDateTime.parse(returnedAtText);
                        } catch (DateTimeParseException e) {
                            throw new DataMappingException(
                                    "Invalid rental return date in database.",
                                    e);
                        }
                    }

                    RentalStatus status;

                    try {
                        status = RentalStatus.valueOf(
                                resultSet.getString("status"));
                    } catch (IllegalArgumentException e) {
                        throw new DataMappingException(
                                "Invalid rental status in database.",
                                e);
                    }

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

        } catch (SQLException e) {
            throw new DatabaseOperationException(
                    "Failed to find rental by ID.",
                    e);
        }

        return null;
    }

    public Rental findActiveByItemId(int itemId) {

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

                    LocalDateTime startTime;

                    try {
                        startTime = LocalDateTime.parse(
                                resultSet.getString("start_time"));
                    } catch (DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid rental start time in database.",
                                e);
                    }

                    LocalDateTime dueDate;

                    try {
                        dueDate = LocalDateTime.parse(
                                resultSet.getString("due_date"));
                    } catch (DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid rental due date in database.",
                                e);
                    }

                    String returnedAtText = resultSet.getString("returned_at");

                    LocalDateTime returnedAt = null;

                    if (returnedAtText != null) {
                        try {
                            returnedAt = LocalDateTime.parse(returnedAtText);
                        } catch (DateTimeParseException e) {
                            throw new DataMappingException(
                                    "Invalid rental return date in database.",
                                    e);
                        }
                    }

                    RentalStatus status;

                    try {
                        status = RentalStatus.valueOf(
                                resultSet.getString("status"));
                    } catch (IllegalArgumentException e) {
                        throw new DataMappingException(
                                "Invalid rental status in database.",
                                e);
                    }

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

        } catch (SQLException e) {
            throw new DatabaseOperationException(
                    "Failed to find active rental by item ID.",
                    e);
        }

        return null;
    }

    public void closeRental(int rentalId) {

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
                throw new RecordNotFoundException(
                        "Active rental not found with ID: " + rentalId);
            }

        } catch (SQLException e) {
            throw new DatabaseOperationException(
                    "Failed to close rental.",
                    e);
        }
    }

    public void closeRental(
            Connection connection,
            int rentalId) throws SQLException {

        String sql = """
                UPDATE rentals
                SET status = 'CLOSED', returned_at = ?
                WHERE rental_id = ? AND status = 'ACTIVE'
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, LocalDateTime.now().toString());
            statement.setInt(2, rentalId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {
                throw new RecordNotFoundException(
                        "Active rental not found with ID: " + rentalId);
            }
        }
    }

    public List<Rental> findAllActiveByOwnerId(int ownerId) {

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

                    LocalDateTime startTime;

                    try {
                        startTime = LocalDateTime.parse(
                                resultSet.getString("start_time"));
                    } catch (DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid rental start time in database.",
                                e);
                    }

                    LocalDateTime dueDate;

                    try {
                        dueDate = LocalDateTime.parse(
                                resultSet.getString("due_date"));
                    } catch (DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid rental due date in database.",
                                e);
                    }

                    String returnedAtText = resultSet.getString("returned_at");

                    LocalDateTime returnedAt = null;

                    if (returnedAtText != null) {
                        try {
                            returnedAt = LocalDateTime.parse(returnedAtText);
                        } catch (DateTimeParseException e) {
                            throw new DataMappingException(
                                    "Invalid rental return date in database.",
                                    e);
                        }
                    }

                    RentalStatus status;

                    try {
                        status = RentalStatus.valueOf(
                                resultSet.getString("status"));
                    } catch (IllegalArgumentException e) {
                        throw new DataMappingException(
                                "Invalid rental status in database.",
                                e);
                    }

                    Rental rental = new Rental(
                            id,
                            itemId,
                            renterId,
                            startTime,
                            dueDate,
                            returnedAt,
                            status);

                    rentals.add(rental);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseOperationException(
                    "Failed to find active rentals by owner ID.",
                    e);
        }

        return rentals;
    }

    public List<RentalDetails> findAllActiveRentalDetailsByOwnerId(int ownerId) {

        String sql = """
                SELECT
                    rentals.rental_id,
                    listed_items.item_name,
                    users.username,
                    rentals.start_time,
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

                    LocalDateTime startTime;
                    LocalDateTime dueDate;

                    try {
                        startTime = LocalDateTime.parse(
                                resultSet.getString("start_time"));

                        dueDate = LocalDateTime.parse(
                                resultSet.getString("due_date"));

                    } catch (DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid rental date in database.",
                                e);
                    }

                    RentalStatus status;

                    try {
                        status = RentalStatus.valueOf(
                                resultSet.getString("status"));

                    } catch (IllegalArgumentException e) {
                        throw new DataMappingException(
                                "Invalid rental status in database.",
                                e);
                    }

                    RentalDetails rentalDetails = new RentalDetails(
                            rentalId,
                            itemName,
                            renterUsername,
                            startTime,
                            dueDate,
                            status);

                    rentalDetailsList.add(rentalDetails);
                }
            }

        } catch (SQLException e) {
            throw new DatabaseOperationException(
                    "Failed to find rental details by owner ID.",
                    e);
        }

        return rentalDetailsList;
    }
}
