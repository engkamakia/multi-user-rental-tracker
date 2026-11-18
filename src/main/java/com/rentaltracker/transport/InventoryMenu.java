
package com.rentaltracker.transport;

import com.rentaltracker.domain.Item;
import com.rentaltracker.service.ItemService;

import java.util.List;
import java.util.Scanner;

public class InventoryMenu {

    private static final int PAGE_SIZE = 5;

    private final Scanner scanner;
    private final ItemService itemService;
    private final int ownerId;

    public InventoryMenu(
            Scanner scanner,
            ItemService itemService,
            int ownerId
    ) {
        this.scanner = scanner;
        this.itemService = itemService;
        this.ownerId = ownerId;
    }

    public void showInventory() {
        int currentPage = 0;

        while (true) {
            List<Item> inventory = itemService.getInventory(ownerId);

            if (inventory.isEmpty()) {
                System.out.println("\nYou have no listed items.");
                return;
            }

            int totalPages = (int) Math.ceil(
                    (double) inventory.size() / PAGE_SIZE
            );

            currentPage = Math.max(
                    0,
                    Math.min(currentPage, totalPages - 1)
            );

            int start = currentPage * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, inventory.size());

            System.out.println("\n========== MY INVENTORY ==========");

            for (int i = start; i < end; i++) {
                Item item = inventory.get(i);

                System.out.printf(
                        "%d. %s | Status: %s%n",
                        i - start + 1,
                        item.getName(),
                        item.getStatus()
                );
            }

            System.out.printf(
                    "%nPage %d of %d%n",
                    currentPage + 1,
                    totalPages
            );

            System.out.println("\nEnter an item number to view details.");
            if (currentPage > 0) {
                System.out.println("P - Previous page");
            }
            if (currentPage < totalPages - 1) {
                System.out.println("N - Next page");
            }
            System.out.println("B - Back");

            System.out.print("Your choice: ");
            String choice = scanner.nextLine().trim();

            if (choice.equalsIgnoreCase("B")) {
                return;
            }

            if (choice.equalsIgnoreCase("N")) {
                if (currentPage < totalPages - 1) {
                    currentPage++;
                }
                continue;
            }

            if (choice.equalsIgnoreCase("P")) {
                if (currentPage > 0) {
                    currentPage--;
                }
                continue;
            }

            try {
                int selectedNumber = Integer.parseInt(choice);

                if (selectedNumber < 1 || selectedNumber > end - start) {
                    System.out.println("Invalid item number.");
                    continue;
                }

                Item selectedItem = inventory.get(
                        start + selectedNumber - 1
                );

                showItemDetails(selectedItem.getId());

            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid choice.");
            }
        }
    }

    private void showItemDetails(int itemId) {
        while (true) {
            try {
                Item item = itemService.getItemDetails(itemId, ownerId);

                System.out.println("\n========== ITEM DETAILS ==========");
                System.out.println("Name: " + item.getName());
                System.out.println("Description: " + item.getDescription());
                System.out.println("Cost per day: " + item.getDailyCost());
                System.out.println("Status: " + item.getStatus());
                System.out.println("Owner ID: " + item.getOwnerId());
                System.out.println("Listed at: " + item.getListedAt());

                System.out.println("\nD - Delist item");
                System.out.println("R - Relist item");
                System.out.println("B - Back to inventory");

                System.out.print("Your choice: ");
                String choice = scanner.nextLine().trim();

                switch (choice.toUpperCase()) {
                    case "D" -> {
                        itemService.delistItem(itemId, ownerId);
                        System.out.println("Item successfully delisted.");
                    }
                    case "R" -> {
                        itemService.relistItem(itemId, ownerId);
                        System.out.println("Item successfully relisted.");
                    }
                    case "B" -> {
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println("Operation failed: " + exception.getMessage());
                System.out.println("Press Enter to continue.");
                scanner.nextLine();
            }
        }
    }
}
