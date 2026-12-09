
package com.rentaltracker;

import com.rentaltracker.domain.User;
import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.security.PasswordHasher;
import com.rentaltracker.service.AuthenticationService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    @TempDir
    Path tempDir;

    private DatabaseConnection databaseConnection;
    private ByteArrayOutputStream output;
    private PrintStream originalOutput;

    @BeforeEach
    void setUp() {

        String databaseUrl = "jdbc:sqlite:"
                + tempDir.resolve("test.db").toAbsolutePath();

        databaseConnection = new DatabaseConnection(databaseUrl);

        output = new ByteArrayOutputStream();
        originalOutput = System.out;
        System.setOut(new PrintStream(output));
    }

    @Test
    void shouldRegisterNewUserOnFirstLaunch() throws Exception {

        Scanner scanner = new Scanner("2\nGeorge\npassword123\n5\n");

        Main.startApplication(databaseConnection, scanner);

        UserRepository userRepository = new UserRepository(databaseConnection);

        User user = userRepository.findByUsername("George");
        String passwordHash = userRepository.findPasswordHashByUsername("George");

        assertNotNull(user);
        assertEquals("George", user.getUsername());
        assertNotNull(passwordHash);
        assertNotEquals("password123", passwordHash);
        assertTrue(output.toString().contains("Welcome, George!"));
    }

    @Test
    void shouldLoginExistingUserWithoutRegisteringAgain() throws Exception {

        databaseConnection.initializeDatabase();

        UserRepository userRepository = new UserRepository(databaseConnection);

        AuthenticationService authenticationService =
                new AuthenticationService(userRepository, new PasswordHasher());

        authenticationService.register("George", "password123");

        Scanner scanner = new Scanner("1\nGeorge\npassword123\n5\n");

        Main.startApplication(databaseConnection, scanner);

        assertTrue(output.toString().contains("Welcome, George!"));
        assertFalse(output.toString().contains("Account created successfully!"));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOutput);
    }
}
