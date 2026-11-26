package com.rentaltracker;

import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.transport.ConsoleMenu;

import java.sql.SQLException;
import java.io.IOException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        DatabaseConnection databaseConnection = new DatabaseConnection();

        try {
            databaseConnection.initializeDatabase();

            Scanner scanner = new Scanner(System.in);

            ConsoleMenu consoleMenu = new ConsoleMenu(scanner);

            consoleMenu.run();

        } catch (SQLException | IOException e) {
            System.out.println("Database initialization failed: " + e.getMessage());
        }
    }
}