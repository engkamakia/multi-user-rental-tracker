
package com.rentaltracker;

import com.rentaltracker.domain.User;
import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.RentalTransactionRepository;
import com.rentaltracker.security.PasswordHasher;
import com.rentaltracker.service.AuthenticationService;
import com.rentaltracker.service.ItemService;
import com.rentaltracker.service.RentalService;
import com.rentaltracker.transport.ConsoleMenu;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

public class Main {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        DatabaseConnection databaseConnection =
                new DatabaseConnection();

        Scanner scanner = new Scanner(System.in);

        startApplication(databaseConnection, scanner);
    }

    static void startApplication(
            DatabaseConnection databaseConnection,
            Scanner scanner) {

        LOGGER.atInfo()
                .addKeyValue("event", "APPLICATION_STARTED")
                .log("Rental tracker application started");

        try {
            databaseConnection.initializeDatabase();

            UserRepository userRepository =
                    new UserRepository(databaseConnection);

            AuthenticationService authenticationService =
                    new AuthenticationService(
                            userRepository,
                            new PasswordHasher());

            User authenticatedUser = authenticateUser(
                    authenticationService,
                    scanner);

            if (authenticatedUser == null) {
                return;
            }

            ItemRepository itemRepository =
                    new ItemRepository(databaseConnection);

            RentalRepository rentalRepository =
                    new RentalRepository(databaseConnection);

            ItemService itemService =
                    new ItemService(
                            itemRepository,
                            rentalRepository,
                            userRepository);

            RentalTransactionRepository rentalTransactionRepository =
                    new RentalTransactionRepository(
                            databaseConnection,
                            rentalRepository,
                            itemRepository);

            RentalService rentalService =
                    new RentalService(
                            rentalRepository,
                            itemRepository,
                            rentalTransactionRepository);

            System.out.println(
                    "Welcome, " + authenticatedUser.getUsername() + "!");

            ConsoleMenu consoleMenu = new ConsoleMenu(
                    scanner,
                    authenticatedUser,
                    itemService,
                    rentalService);

            consoleMenu.run();

        } catch (Exception e) {

            LOGGER.atError()
                    .addKeyValue("event", "APPLICATION_ERROR")
                    .setCause(e)
                    .log("An application error occurred");

            System.out.println(
                    "Application error: " + e.getMessage());

        } finally {

            LOGGER.atInfo()
                    .addKeyValue("event", "APPLICATION_STOPPED")
                    .log("Rental tracker application stopped");
        }
    }

    private static User authenticateUser(
            AuthenticationService authenticationService,
            Scanner scanner) {

        while (true) {

            System.out.println("\n=== Rental tracker ===");
            System.out.println("Do you have an account?");
            System.out.println("1) Log in");
            System.out.println("2) Register");
            System.out.println("3) Exit");
            System.out.print("> ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    System.out.print("Username: ");
                    String loginUsername = scanner.nextLine().trim();

                    System.out.print("Password: ");
                    String loginPassword = scanner.nextLine();

                    User loggedInUser = authenticationService.login(
                            loginUsername,
                            loginPassword);

                    if (loggedInUser != null) {
                        return loggedInUser;
                    }

                    System.out.println(
                            "Invalid username or password.");
                    break;

                case "2":
                    System.out.print("Choose a username: ");
                    String username = scanner.nextLine().trim();

                    System.out.print("Choose a password: ");
                    String password = scanner.nextLine();

                    try {
                        User registeredUser =
                                authenticationService.register(
                                        username,
                                        password);

                        System.out.println(
                                "Account created successfully!");

                        return registeredUser;

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }

                    break;

                case "3":
                    System.out.println("Goodbye!");
                    return null;

                default:
                    System.out.println(
                            "Invalid choice. Please choose 1, 2 or 3.");
            }
        }
    }
}
