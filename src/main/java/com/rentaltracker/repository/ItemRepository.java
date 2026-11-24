package com.rentaltracker.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.infrastructure.DatabaseConnection;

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

    public List<Item> findAllByOwnerId(int ownerId) throws SQLException {

        List<Item> items = new ArrayList<>();

        String sql = "SELECT * FROM listed_items WHERE owner_id = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ownerId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    int itemId = resultSet.getInt("item_id");
                    int itemOwnerId = resultSet.getInt("owner_id");
                    String name = resultSet.getString("item_name");
                    String description = resultSet.getString("description");
                    double costPerDay = resultSet.getDouble("cost_per_day");

                    ItemStatus status = ItemStatus.valueOf(
                            resultSet.getString("status"));

                    String createdAtText = resultSet.getString("created_at");

                    LocalDateTime createdAt = LocalDateTime.parse(
                            createdAtText.replace(" ", "T"));

                    Item item = new Item(
                            itemId,
                            itemOwnerId,
                            name,
                            description,
                            costPerDay,
                            status,
                            createdAt);

                    items.add(item);
                }
            }
        }

        return items;
    }

    public void updateStatus(int itemId, ItemStatus status) throws SQLException {

        String sql = "UPDATE listed_items SET status = ? WHERE item_id = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status.name());
            statement.setInt(2, itemId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {
                throw new SQLException("Item not found with ID: " + itemId);
            }
        }
    }
}