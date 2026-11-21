package com.rentaltracker.repository;

import com.rentaltracker.domain.User;
import com.rentaltracker.infrastructure.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import java.sql.ResultSet;
import java.time.LocalDateTime;

public class UserRepository {

    private final DatabaseConnection databaseConnection;

    public UserRepository(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    public void save(User user) throws SQLException {

        String sql = "INSERT INTO users (username) VALUES (?)";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());

            statement.executeUpdate();
        }
    }

    public User findByUsername(String username) throws SQLException {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    int id = resultSet.getInt("id");
                    String foundUsername = resultSet.getString("username");

                    String createdAtText = resultSet.getString("created_at");
                    LocalDateTime createdAt = LocalDateTime.parse(
                            createdAtText.replace(" ", "T"));

                    return new User(id, foundUsername, createdAt);
                }
            }
        }

        return null;
    }

    public User findById(int id) throws SQLException {

        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection connection = databaseConnection.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    String username = resultSet.getString("username");

                    String createdAtText = resultSet.getString("created_at");
                    LocalDateTime createdAt = LocalDateTime.parse(
                            createdAtText.replace(" ", "T"));

                    return new User(id, username, createdAt);
                }
            }
        }

        return null;
    }
}