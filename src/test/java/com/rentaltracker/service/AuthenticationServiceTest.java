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

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;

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

    @Test
void shouldLogUserRegistrationWithoutExposingPasswordOrHash() {

    Logger logger = (Logger) LoggerFactory.getLogger(
            AuthenticationService.class
    );

    ListAppender<ILoggingEvent> listAppender =
            new ListAppender<>();

    listAppender.start();
    logger.addAppender(listAppender);

    String plainPassword = "SecurePassword123";

    try {
        User user = authenticationService.register(
                "george",
                plainPassword
        );

        assertNotNull(user);

        String storedHash =
                userRepository.findPasswordHashByUsername("george");

        assertNotNull(storedHash);

        assertTrue(
                listAppender.list.stream()
                        .anyMatch(event ->
                                event.getKeyValuePairs().stream()
                                        .anyMatch(pair ->
                                                pair.key.equals("event")
                                                        && pair.value.equals("USER_REGISTERED")
                                        )
                        )
        );

        StringBuilder capturedLogs = new StringBuilder();

        for (ILoggingEvent event : listAppender.list) {
            capturedLogs.append(event.getFormattedMessage());
            capturedLogs.append(event.getKeyValuePairs());
        }

        assertFalse(capturedLogs.toString().contains(plainPassword));
        assertFalse(capturedLogs.toString().contains(storedHash));

    } finally {
        logger.detachAppender(listAppender);
        listAppender.stop();
    }
}
}