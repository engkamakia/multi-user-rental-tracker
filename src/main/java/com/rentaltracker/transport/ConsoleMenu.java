package com.rentaltracker.transport;

import java.util.Scanner;

public class ConsoleMenu {

    private final Scanner scanner;

    public ConsoleMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMainMenu() {
        System.out.println("\n=== Rental tracker ===");
        System.out.println("1) List an item");
        System.out.println("2) View my inventory");
        System.out.println("3) Record a rental");
        System.out.println("4) Confirm a return");
        System.out.println("5) Exit");
        System.out.print("> ");
    }

    public int getMenuChoice() {
        return Integer.parseInt(scanner.nextLine());
    }

    public void run() {
        boolean running = true;

        while (running) {
            showMainMenu();

            int choice = getMenuChoice();

            switch (choice) {
                case 1:
                    System.out.println("List an item selected.");
                    break;
                case 2:
                    System.out.println("View my inventory selected.");
                    break;
                case 3:
                    System.out.println("Record a rental selected.");
                    break;
                case 4:
                    System.out.println("Confirm a return selected.");
                    break;
                case 5:
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please choose 1 to 5.");
            }
        }
    }
}