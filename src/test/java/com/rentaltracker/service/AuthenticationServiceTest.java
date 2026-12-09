package com.rentaltracker.service;

import com.rentaltracker.domain.User;
import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.security.PasswordHasher;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationServiceTest {

    @TempDir
    Path tempDir;

    private AuthenticationService authenticationService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() throws SQLException, IOException {

        String databasePath = tempDir.resolve("test.db").toString();

        DatabaseConnection databaseConnection =
                new DatabaseConnection("jdbc:sqlite:" + databasePath);

        databaseConnection.initializeDatabase();

        userRepository = new UserRepository(databaseConnection);

        PasswordHasher passwordHasher = new PasswordHasher();

        authenticationService =
                new AuthenticationService(userRepository, passwordHasher);
    }

    @Test
    void shouldRegisterUserSuccessfully() {

        User user = authenticationService.register(
                "george",
                "SecurePassword123");

        assertNotNull(user);
        assertEquals("george", user.getUsername());

        String storedHash =
                userRepository.findPasswordHashByUsername("george");

        assertNotNull(storedHash);
        assertNotEquals("SecurePassword123", storedHash);
    }

    @Test
    void shouldRejectDuplicateUsername() {

        authenticationService.register("george", "SecurePassword123");

        assertThrows(
                IllegalArgumentException.class,
                () -> authenticationService.register(
                        "george",
                        "AnotherPassword123"));
    }

    @Test
    void shouldLoginWithCorrectCredentials() {

        authenticationService.register("george", "SecurePassword123");

        User user = authenticationService.login(
                "george",
                "SecurePassword123");

        assertNotNull(user);
        assertEquals("george", user.getUsername());
    }

    @Test
    void shouldRejectIncorrectPassword() {

        authenticationService.register("george", "SecurePassword123");

        User user = authenticationService.login(
                "george",
                "WrongPassword123");

        assertNull(user);
    }

    @Test
    void shouldRejectUnknownUsername() {

        User user = authenticationService.login(
                "unknown",
                "SecurePassword123");

        assertNull(user);
    }
}