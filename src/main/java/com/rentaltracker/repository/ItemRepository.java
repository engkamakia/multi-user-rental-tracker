package com.rentaltracker.repository;

import com.rentaltracker.infrastructure.DatabaseConnection;

import com.rentaltracker.domain.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ItemRepository {

    private final DatabaseConnection databaseConnection;

    public ItemRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public void save(Item item) throws SQLException {

    String sql = """
            INSERT INTO listed_items
            (owner_id, item_name, description, cost_per_day, status)
            VALUES (?, ?, ?, ?, ?)
            """;

    try (Connection connection = databaseConnection.connect();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, item.getOwnerId());
        statement.setString(2, item.getName());
        statement.setString(3, item.getDescription());
        statement.setDouble(4, item.getCostPerDay());
        statement.setString(5, item.getStatus().name());

        statement.executeUpdate();
    }
}
}