package com.rentaltracker.transport;

import java.util.Scanner;

public class ConsoleMenu {

    private final Scanner scanner;

    public ConsoleMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMainMenu() {
        System.out.println("\n===== RENTAL TRACKER =====");
        System.out.println("1. Manage my items");
        System.out.println("2. Rent an item");
        System.out.println("3. Confirm a return");
        System.out.println("4. Exit");
        System.out.print("Choose an option: ");
    }
}