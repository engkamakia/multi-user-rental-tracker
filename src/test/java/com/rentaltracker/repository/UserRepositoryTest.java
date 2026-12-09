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
import com.rentaltracker.exception.DataMappingException;
import com.rentaltracker.exception.DatabaseConstraintException;

import java.sql.Connection;
import java.sql.Statement;

import com.rentaltracker.exception.DatabaseOperationException;

class UserRepositoryTest {

    @TempDir
    Path tempDir;

    private UserRepository userRepository;
    private DatabaseConnection databaseConnection;

    @BeforeEach
    void setUp() throws SQLException, IOException {

        String databasePath = tempDir.resolve("test.db").toString();

        databaseConnection = new DatabaseConnection("jdbc:sqlite:" + databasePath);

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

    @Test
    void shouldEnableForeignKeyEnforcement() throws SQLException {

        try (Connection connection = databaseConnection.connect();
                Statement statement = connection.createStatement()) {

            var resultSet = statement.executeQuery("PRAGMA foreign_keys");

            assertTrue(resultSet.next());
            assertEquals(1, resultSet.getInt(1));
        }
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() throws SQLException {
        User user1 = new User(0, "george", null);
        User user2 = new User(0, "george", null);

        userRepository.save(user1);

        assertThrows(
                DatabaseConstraintException.class,
                () -> userRepository.save(user2));
    }

    @Test
    void shouldThrowDataMappingExceptionWhenCreatedAtIsInvalid() throws SQLException {

        User user = new User(0, "George", null);

        userRepository.save(user);

        try (Connection connection = databaseConnection.connect();
                Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "UPDATE users SET created_at = 'invalid-date' WHERE username = 'George'");
        }

        assertThrows(
                DataMappingException.class,
                () -> userRepository.findByUsername("George"));
    }

    @Test
    void shouldConvertDatabaseFailureIntoDatabaseOperationException() throws SQLException {

        try (Connection connection = databaseConnection.connect();
                Statement statement = connection.createStatement()) {

            statement.execute("DROP TABLE users");
        }

        assertThrows(
                DatabaseOperationException.class,
                () -> userRepository.findById(1));
    }

    @Test
void shouldSaveAndRetrievePasswordHash() {

    User user = new User(0, "George", null);
    String passwordHash = "sample-argon2-hash";

    userRepository.save(user, passwordHash);

    String storedHash = userRepository.findPasswordHashByUsername("George");

    assertNotNull(storedHash);
    assertEquals(passwordHash, storedHash);
}

@Test
void shouldReturnNullWhenPasswordHashDoesNotExist() {

    String storedHash = userRepository.findPasswordHashByUsername("Unknown");

    assertNull(storedHash);
}
}