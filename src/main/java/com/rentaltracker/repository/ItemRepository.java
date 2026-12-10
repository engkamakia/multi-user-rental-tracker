
package com.rentaltracker.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.exception.DataMappingException;
import com.rentaltracker.exception.DatabaseConstraintException;
import com.rentaltracker.exception.DatabaseOperationException;
import com.rentaltracker.exception.RecordNotFoundException;
import com.rentaltracker.infrastructure.DatabaseConnection;

public class ItemRepository {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ItemRepository.class);

    private final DatabaseConnection databaseConnection;

    public ItemRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public int save(Item item) {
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

        } catch (SQLException e) {
            logDatabaseError("ITEM_SAVE_FAILED", e,
                    "ownerId", item.getOwnerId());

            if (e.getErrorCode() == 19) {
                throw new DatabaseConstraintException(
                        "Cannot save item because its owner does not exist or a database constraint was violated.",
                        e);
            }

            throw new DatabaseOperationException(
                    "Failed to save item.",
                    e);
        }

        LOGGER.atError()
                .addKeyValue("event", "ITEM_SAVE_FAILED")
                .addKeyValue("ownerId", item.getOwnerId())
                .log("No generated item ID was returned.");

        throw new DatabaseOperationException(
                "Failed to save item: no ID was generated.",
                new SQLException("No generated ID was returned."));
    }

    public Item findById(int id) {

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

                    ItemStatus status;

                    try {
                        status = ItemStatus.valueOf(resultSet.getString("status"));
                    } catch (IllegalArgumentException e) {
                        throw new DataMappingException(
                                "Invalid item status in database.",
                                e);
                    }

                    String createdAtText = resultSet.getString("created_at");

                    LocalDateTime createdAt;

                    try {
                        createdAt = LocalDateTime.parse(
                                createdAtText.replace(" ", "T"));
                    } catch (java.time.format.DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid item creation date in database.",
                                e);
                    }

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

        } catch (SQLException e) {
            logDatabaseError("ITEM_FIND_BY_ID_FAILED", e,
                    "itemId", id);

            throw new DatabaseOperationException(
                    "Failed to find item by ID.",
                    e);
        }

        return null;
    }

    public List<Item> findAllByOwnerId(int ownerId) {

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

                    ItemStatus status;

                    try {
                        status = ItemStatus.valueOf(resultSet.getString("status"));
                    } catch (IllegalArgumentException e) {
                        throw new DataMappingException(
                                "Invalid item status in database.",
                                e);
                    }

                    String createdAtText = resultSet.getString("created_at");

                    LocalDateTime createdAt;

                    try {
                        createdAt = LocalDateTime.parse(
                                createdAtText.replace(" ", "T"));
                    } catch (java.time.format.DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid item creation date in database.",
                                e);
                    }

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

        } catch (SQLException e) {
            logDatabaseError("ITEM_FIND_BY_OWNER_FAILED", e,
                    "ownerId", ownerId);

            throw new DatabaseOperationException(
                    "Failed to find items by owner ID.",
                    e);
        }

        return items;
    }

    public List<Item> findAvailableItemsExcludingOwner(int ownerId) {

        List<Item> items = new ArrayList<>();

        String sql = """
                SELECT * FROM listed_items
                WHERE owner_id != ?
                AND status = 'AVAILABLE'
                ORDER BY item_id
                """;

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

                    ItemStatus status;

                    try {
                        status = ItemStatus.valueOf(resultSet.getString("status"));
                    } catch (IllegalArgumentException e) {
                        throw new DataMappingException(
                                "Invalid item status in database.",
                                e);
                    }

                    String createdAtText = resultSet.getString("created_at");

                    LocalDateTime createdAt;

                    try {
                        createdAt = LocalDateTime.parse(
                                createdAtText.replace(" ", "T"));
                    } catch (java.time.format.DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid item creation date in database.",
                                e);
                    }

                    items.add(new Item(
                            itemId,
                            itemOwnerId,
                            name,
                            description,
                            costPerDay,
                            status,
                            createdAt));
                }
            }

        } catch (SQLException e) {
            logDatabaseError("AVAILABLE_ITEMS_QUERY_FAILED", e,
                    "ownerId", ownerId);

            throw new DatabaseOperationException(
                    "Failed to retrieve available listings.",
                    e);
        }

        return items;
    }

    public void updateStatus(int itemId, ItemStatus status) {

        String sql = "UPDATE listed_items SET status = ? WHERE item_id = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status.name());
            statement.setInt(2, itemId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {
                throw new RecordNotFoundException(
                        "Item not found with ID: " + itemId);
            }

        } catch (SQLException e) {
            logDatabaseError("ITEM_STATUS_UPDATE_FAILED", e,
                    "itemId", itemId);

            throw new DatabaseOperationException(
                    "Failed to update item status.",
                    e);
        }
    }

    public void updateStatus(
            Connection connection,
            int itemId,
            ItemStatus status) throws SQLException {

        String sql = "UPDATE listed_items SET status = ? WHERE item_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status.name());
            statement.setInt(2, itemId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {
                throw new RecordNotFoundException(
                        "Item not found with ID: " + itemId);
            }

        } catch (SQLException e) {
            logDatabaseError("ITEM_STATUS_UPDATE_FAILED", e,
                    "itemId", itemId);

            throw e;
        }
    }

    private void logDatabaseError(
            String event,
            SQLException exception,
            String fieldName,
            int fieldValue) {

        LOGGER.atError()
                .addKeyValue("event", event)
                .addKeyValue(fieldName, fieldValue)
                .setCause(exception)
                .log("Item repository database operation failed.");
    }
}
