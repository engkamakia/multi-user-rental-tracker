package com.rentaltracker.repository;

import com.rentaltracker.infrastructure.DatabaseConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

import com.rentaltracker.domain.User;

class UserRepositoryTest {

    @TempDir
    Path tempDir;

    private UserRepository userRepository;

    @BeforeEach
    void setUp() throws SQLException, IOException {

        String databasePath = tempDir.resolve("test.db").toString();

        DatabaseConnection databaseConnection = new DatabaseConnection("jdbc:sqlite:" + databasePath);

        databaseConnection.initializeDatabase();

        userRepository = new UserRepository(databaseConnection);
    }

    @Test
    void shouldSaveAndFindUserByUsername() throws SQLException {

        User user = new User(0, "George", null);

        userRepository.save(user);

        User foundUser = userRepository.findByUsername("George");

        assertNotNull(foundUser);
        assertEquals("George", foundUser.getUsername());
    }

    @Test
    void shouldFindUserById() throws SQLException {

        User user = new User(0, "George", null);

        userRepository.save(user);

        User foundUser = userRepository.findByUsername("George");

        User userById = userRepository.findById(foundUser.getId());

        assertNotNull(userById);
        assertEquals("George", userById.getUsername());
    }

    @Test
    void shouldReturnNullWhenUserDoesNotExist() throws SQLException {

        User foundUser = userRepository.findByUsername("Unknown");

        assertNull(foundUser);
    }

    @Test
    void shouldReturnNullWhenUserIdDoesNotExist() throws SQLException {

        User foundUser = userRepository.findById(999);

        assertNull(foundUser);
    }
}