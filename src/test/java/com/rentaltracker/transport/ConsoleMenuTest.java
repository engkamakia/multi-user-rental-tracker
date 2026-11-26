
package com.rentaltracker.transport;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsoleMenuTest {

    private ByteArrayOutputStream output;
    private PrintStream originalOutput;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
        originalOutput = System.out;
        System.setOut(new PrintStream(output));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOutput);
    }

    @Test
    void shouldDisplayMainMenu() {

        ConsoleMenu menu = new ConsoleMenu(
                new Scanner(""),
                null,
                null,
                null);

        menu.showMainMenu();

        String result = output.toString();

        assertTrue(result.contains("Rental tracker"));
        assertTrue(result.contains("1) List an item"));
        assertTrue(result.contains("2) View my inventory"));
        assertTrue(result.contains("3) Record a rental"));
        assertTrue(result.contains("4) Confirm a return"));
        assertTrue(result.contains("5) Exit"));
    }

    @Test
    void shouldExitWhenUserChoosesFive() {

        ConsoleMenu menu = new ConsoleMenu(
                new Scanner("5\n"),
                null,
                null,
                null);

        menu.run();

        assertTrue(output.toString().contains("Goodbye!"));
    }

    @Test
    void shouldDisplayErrorForInvalidChoice() {

        ConsoleMenu menu = new ConsoleMenu(
                new Scanner("9\n5\n"),
                null,
                null,
                null);

        menu.run();

        assertTrue(output.toString().contains(
                "Invalid choice. Please choose 1 to 5."));
        assertTrue(output.toString().contains("Goodbye!"));
    }
}
