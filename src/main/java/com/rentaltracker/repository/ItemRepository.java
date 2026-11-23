package com.rentaltracker.repository;

import com.rentaltracker.infrastructure.DatabaseConnection;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;


import java.sql.ResultSet;

public class ItemRepository {

    private final DatabaseConnection databaseConnection;

    public ItemRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public int save(Item item) throws SQLException {

        String sql = """
                INSERT INTO listed_items
                (owner_id, item_name, description, cost_per_day, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(
                        sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, item.getOwnerId());
            statement.setString(2, item.getName());
            statement.setString(3, item.getDescription());
            statement.setDouble(4, item.getCostPerDay());
            statement.setString(5, item.getStatus().name());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to save item: no ID was generated.");

    }

    public Item findById(int id) throws SQLException {

        String sql = "SELECT * FROM listed_items WHERE item_id = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    int itemId = resultSet.getInt("item_id");
                    int ownerId = resultSet.getInt("owner_id");
                    String name = resultSet.getString("item_name");
                    String description = resultSet.getString("description");
                    double costPerDay = resultSet.getDouble("cost_per_day");

                    ItemStatus status = ItemStatus.valueOf(
                            resultSet.getString("status"));

                    String createdAtText = resultSet.getString("created_at");

                    LocalDateTime createdAt = LocalDateTime.parse(
                            createdAtText.replace(" ", "T"));

                    return new Item(
                            itemId,
                            ownerId,
                            name,
                            description,
                            costPerDay,
                            status,
                            createdAt);
                }
            }
        }

        return null;
    }
}