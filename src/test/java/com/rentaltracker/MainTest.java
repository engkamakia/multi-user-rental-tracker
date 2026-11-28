
package com.rentaltracker;

import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.domain.User;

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
    void shouldCreateOwnerAccountOnFirstLaunch() throws Exception {

        Scanner scanner = new Scanner("George\n5\n");

        Main.startApplication(databaseConnection, scanner);

        UserRepository userRepository = new UserRepository(databaseConnection);

        User owner = userRepository.findById(1);

        assertNotNull(owner);
        assertEquals("George", owner.getUsername());
        assertTrue(output.toString().contains("Welcome, George!"));
    }

    @Test
    void shouldLoadExistingOwnerWithoutAskingForUsername() throws Exception {

        databaseConnection.initializeDatabase();

        UserRepository userRepository = new UserRepository(databaseConnection);

        userRepository.save(new User(0, "George", null));

        Scanner scanner = new Scanner("5\n");

        Main.startApplication(databaseConnection, scanner);

        assertTrue(output.toString().contains("Welcome, George!"));
        assertFalse(output.toString().contains("Enter your username:"));
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        System.setOut(originalOutput);
    }
}
