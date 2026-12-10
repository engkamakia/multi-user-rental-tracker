
package com.rentaltracker.repository;

import com.rentaltracker.domain.User;
import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.exception.DataMappingException;
import com.rentaltracker.exception.DatabaseConstraintException;
import com.rentaltracker.exception.DatabaseOperationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class UserRepository {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(UserRepository.class);

    private final DatabaseConnection databaseConnection;

    public UserRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public void save(User user) {

        String sql = "INSERT INTO users (username) VALUES (?)";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());
            statement.executeUpdate();

        } catch (SQLException e) {

            logDatabaseError(
                    "USER_SAVE_FAILED",
                    e,
                    user.getUsername());

            if (e.getErrorCode() == 19) {
                throw new DatabaseConstraintException(
                        "Username already exists.",
                        e);
            }

            throw new DatabaseOperationException(
                    "Failed to save user.",
                    e);
        }
    }

    public void save(User user, String passwordHash) {

        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, passwordHash);
            statement.executeUpdate();

        } catch (SQLException e) {

            logDatabaseError(
                    "USER_REGISTRATION_SAVE_FAILED",
                    e,
                    user.getUsername());

            if (e.getErrorCode() == 19) {
                throw new DatabaseConstraintException(
                        "Username already exists.",
                        e);
            }

            throw new DatabaseOperationException(
                    "Failed to save user.",
                    e);
        }
    }

    public String findPasswordHashByUsername(String username) {

        String sql = "SELECT password FROM users WHERE username = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("password");
                }
            }

        } catch (SQLException e) {

            logDatabaseError(
                    "USER_PASSWORD_HASH_LOOKUP_FAILED",
                    e,
                    username);

            throw new DatabaseOperationException(
                    "Failed to retrieve user password hash.",
                    e);
        }

        return null;
    }

    public User findByUsername(String username) {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    int id = resultSet.getInt("id");
                    String foundUsername = resultSet.getString("username");

                    String createdAtText = resultSet.getString("created_at");
                    LocalDateTime createdAt;

                    try {
                        createdAt = LocalDateTime.parse(
                                createdAtText.replace(" ", "T"));
                    } catch (java.time.format.DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid user creation date in database.",
                                e);
                    }

                    return new User(id, foundUsername, createdAt);
                }
            }

        } catch (SQLException e) {

            logDatabaseError(
                    "USER_FIND_BY_USERNAME_FAILED",
                    e,
                    username);

            throw new DatabaseOperationException(
                    "Failed to find user by username.",
                    e);
        }

        return null;
    }

    public User findById(int id) {

        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    String username = resultSet.getString("username");

                    String createdAtText = resultSet.getString("created_at");
                    LocalDateTime createdAt;

                    try {
                        createdAt = LocalDateTime.parse(
                                createdAtText.replace(" ", "T"));
                    } catch (java.time.format.DateTimeParseException e) {
                        throw new DataMappingException(
                                "Invalid user creation date in database.",
                                e);
                    }

                    return new User(id, username, createdAt);
                }
            }

        } catch (SQLException e) {

            LOGGER.atError()
                    .addKeyValue("event", "USER_FIND_BY_ID_FAILED")
                    .addKeyValue("userId", id)
                    .setCause(e)
                    .log("Failed to retrieve user.");

            throw new DatabaseOperationException(
                    "Failed to find user by ID.",
                    e);
        }

        return null;
    }

    private void logDatabaseError(
            String event,
            SQLException exception,
            String username) {

        LOGGER.atError()
                .addKeyValue("event", event)
                .addKeyValue("username", username)
                .setCause(exception)
                .log("User repository database operation failed.");
    }
}
