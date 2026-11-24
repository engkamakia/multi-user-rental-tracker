package com.rentaltracker.repository;

import com.rentaltracker.infrastructure.DatabaseConnection;

import com.rentaltracker.domain.Rental;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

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
}