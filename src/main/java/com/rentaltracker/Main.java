
package com.rentaltracker;

import com.rentaltracker.domain.User;
import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.service.ItemService;
import com.rentaltracker.service.RentalService;
import com.rentaltracker.transport.ConsoleMenu;

import java.sql.SQLException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        DatabaseConnection databaseConnection =
                new DatabaseConnection();

        Scanner scanner = new Scanner(System.in);

        startApplication(databaseConnection, scanner);
    }

    static void startApplication(
            DatabaseConnection databaseConnection,
            Scanner scanner) {

        try {
            databaseConnection.initializeDatabase();

            UserRepository userRepository =
                    new UserRepository(databaseConnection);

            ItemRepository itemRepository =
                    new ItemRepository(databaseConnection);

            RentalRepository rentalRepository =
                    new RentalRepository(databaseConnection);

            User owner = userRepository.findById(1);

            if (owner == null) {
                System.out.print("Enter your username: ");
                String username = scanner.nextLine().trim();

                User newUser = new User(
                        0,
                        username,
                        LocalDateTime.now()
                );

                userRepository.save(newUser);
                owner = userRepository.findByUsername(username);
            }

            System.out.println("Welcome, " + owner.getUsername() + "!");

            ItemService itemService =
                    new ItemService(itemRepository, rentalRepository);

            RentalService rentalService =
                    new RentalService(
                            databaseConnection,
                            rentalRepository,
                            itemRepository,
                            userRepository
                    );

            ConsoleMenu consoleMenu = new ConsoleMenu(
                    scanner,
                    owner,
                    itemService,
                    rentalService
            );

            consoleMenu.run();

        } catch (SQLException | IOException e) {
            System.out.println("Application error: " + e.getMessage());
        }
    }
}
