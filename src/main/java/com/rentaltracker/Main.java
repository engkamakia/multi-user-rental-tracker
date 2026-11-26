package com.rentaltracker;

import com.rentaltracker.domain.User;
import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.transport.ConsoleMenu;

import java.sql.SQLException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        DatabaseConnection databaseConnection = new DatabaseConnection();
        Scanner scanner = new Scanner(System.in);

        try {
            databaseConnection.initializeDatabase();

            UserRepository userRepository =
                    new UserRepository(databaseConnection);

            // Load the existing owner account.
            User owner = userRepository.findById(1);

            // Create the owner account on the first launch.
            if (owner == null) {
                System.out.print("Enter your username: ");
                String username = scanner.nextLine();

                User newUser = new User(
                        0,
                        username,
                        LocalDateTime.now()
                );

                userRepository.save(newUser);
                owner = userRepository.findByUsername(username);
            }

            System.out.println("Welcome, " + owner.getUsername() + "!");

            ConsoleMenu consoleMenu = new ConsoleMenu(scanner);
            consoleMenu.run();

        } catch (SQLException | IOException e) {
            System.out.println("Application error: " + e.getMessage());
        }
    }
}