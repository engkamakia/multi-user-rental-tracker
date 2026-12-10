
package com.rentaltracker.transport;

import com.rentaltracker.domain.User;
import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.RentalDetails;
import com.rentaltracker.service.ItemService;
import com.rentaltracker.service.RentalService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ConsoleMenu.class);

    private final Scanner scanner;
    private final User owner;
    private final ItemService itemService;
    private final RentalService rentalService;

    private static final int PAGE_SIZE = 5;

    public ConsoleMenu(
            Scanner scanner,
            User owner,
            ItemService itemService,
            RentalService rentalService) {

        this.scanner = scanner;
        this.owner = owner;
        this.itemService = itemService;
        this.rentalService = rentalService;
    }

    // Main menu

    public void showMainMenu() {
        System.out.println("\n=== Rental tracker ===");
        System.out.println("1) List an item");
        System.out.println("2) View my inventory");
        System.out.println("3) Browse listings");
        System.out.println("4) Confirm a return");
        System.out.println("5) Exit");
        System.out.print("> ");
    }

    public void run() {

        boolean running = true;

        while (running) {

            showMainMenu();

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {

                    case "1":
                        listItem();
                        break;

                    case "2":
                        viewInventory();
                        break;

                    case "3":
                        browseListings();
                        break;

                    case "4":
                        confirmReturn();
                        break;

                    case "5":
                        running = false;
                        System.out.println("Goodbye!");
                        break;

                    default:
                        LOGGER.atWarn()
                                .addKeyValue("event", "INVALID_MENU_CHOICE")
                                .log("User entered an invalid menu choice");

                        System.out.println(
                                "Invalid choice. Please choose 1 to 5.");
                }

            } catch (SQLException e) {

                LOGGER.atError()
                        .addKeyValue("event", "MENU_DATABASE_ERROR")
                        .addKeyValue(
                                "userId",
                                owner != null ? owner.getId() : null)
                        .setCause(e)
                        .log("Database error while processing menu action");

                System.out.println(
                        "Database error: " + e.getMessage());
            }
        }
    }

    // List an item

    private void listItem() {

        System.out.println("\n=== List an item ===");

        System.out.print("Item name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Description: ");
        String description = scanner.nextLine().trim();

        System.out.print("Cost per day: ");
        String costInput = scanner.nextLine().trim();

        try {
            double costPerDay = Double.parseDouble(costInput);

            itemService.createItem(
                    owner.getId(),
                    name,
                    description,
                    costPerDay);

            LOGGER.atInfo()
                    .addKeyValue("event", "MENU_ITEM_LISTING_REQUESTED")
                    .addKeyValue("userId", owner.getId())
                    .log("User successfully listed an item");

            System.out.println("Item listed successfully!");

        } catch (NumberFormatException e) {

            LOGGER.atWarn()
                    .addKeyValue("event", "INVALID_ITEM_COST_INPUT")
                    .addKeyValue("userId", owner.getId())
                    .log("User entered an invalid item cost");

            System.out.println("Please enter a valid amount.");

        } catch (IllegalArgumentException e) {

            LOGGER.atWarn()
                    .addKeyValue("event", "ITEM_LISTING_REJECTED")
                    .addKeyValue("userId", owner.getId())
                    .addKeyValue("reason", e.getMessage())
                    .log("Item listing was rejected");

            System.out.println(
                    "Unable to list item: " + e.getMessage());
        }
    }

    // View personal inventory

    private void viewInventory() throws SQLException {

        int page = 0;

        while (true) {

            List<Item> items =
                    itemService.getOwnerInventory(owner.getId());

            if (items.isEmpty()) {
                System.out.println(
                        "\nYou have not listed any items yet.");
                return;
            }

            int totalPages = (int) Math.ceil(
                    (double) items.size() / PAGE_SIZE);

            if (page >= totalPages) {
                page = totalPages - 1;
            }

            int start = page * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, items.size());

            System.out.println("\n=== My inventory ===");
            System.out.println("Page " + (page + 1) + " of " + totalPages);

            for (int i = start; i < end; i++) {

                Item item = items.get(i);

                System.out.println(
                        (i - start + 1) + ") "
                                + item.getName()
                                + " - "
                                + item.getStatus().name().toLowerCase());
            }

            System.out.println("0) Back to menu");

            if (page > 0) {
                System.out.println("P) Previous page");
            }

            if (page < totalPages - 1) {
                System.out.println("N) Next page");
            }

            System.out.print("> ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                return;
            }

            if (choice.equalsIgnoreCase("N")
                    && page < totalPages - 1) {
                page++;
                continue;
            }

            if (choice.equalsIgnoreCase("P") && page > 0) {
                page--;
                continue;
            }

            try {
                int selected = Integer.parseInt(choice);

                if (selected >= 1 && selected <= end - start) {

                    Item item = items.get(start + selected - 1);

                    showItemDetails(item);

                } else {
                    System.out.println("Invalid item number.");
                }

            } catch (NumberFormatException e) {

                LOGGER.atWarn()
                        .addKeyValue("event", "INVALID_INVENTORY_CHOICE")
                        .addKeyValue("userId", owner.getId())
                        .log("User entered an invalid inventory choice");

                System.out.println("Invalid choice.");
            }
        }
    }

    // Item details, delisting and relisting

    private void showItemDetails(Item item) {

        System.out.println("\n=== Item details ===");
        System.out.println("Name: " + item.getName());
        System.out.println("Description: " + item.getDescription());
        System.out.println("Cost per day: " + item.getCostPerDay());
        System.out.println(
                "Status: " + item.getStatus().name().toLowerCase());
        System.out.println("Owner: " + owner.getUsername());
        System.out.println("Listed on: " + item.getCreatedAt());

        if (item.getStatus().name().equals("UNLISTED")) {
            System.out.println("\n1) Relist item");
        } else {
            System.out.println("\n1) Delist item");
        }

        System.out.println("0) Back");
        System.out.print("> ");

        String choice = scanner.nextLine().trim();

        try {

            if (choice.equals("1")) {

                if (item.getStatus().name().equals("UNLISTED")) {

                    itemService.relistItem(
                            item.getId(),
                            owner.getId());

                    System.out.println("Item relisted successfully!");

                } else {

                    itemService.delistItem(
                            item.getId(),
                            owner.getId());

                    System.out.println("Item delisted successfully!");
                }

            } else if (!choice.equals("0")) {

                System.out.println("Invalid choice.");
            }

        } catch (IllegalArgumentException e) {

            LOGGER.atWarn()
                    .addKeyValue("event", "ITEM_STATUS_UPDATE_REJECTED")
                    .addKeyValue("userId", owner.getId())
                    .addKeyValue("itemId", item.getId())
                    .addKeyValue("reason", e.getMessage())
                    .log("Item status update was rejected");

            System.out.println(
                    "Unable to update item: " + e.getMessage());
        }

        System.out.println("\nPress Enter to continue.");
        scanner.nextLine();
    }

    // Browse and rent items belonging to other users

    private void browseListings() throws SQLException {

        System.out.println("\n=== Browse listings ===");

        List<Item> items =
                itemService.getAvailableListings(owner.getId());

        if (items.isEmpty()) {
            System.out.println(
                    "There are no available listings from other users.");
            return;
        }

        int page = 0;

        while (true) {

            int totalPages = (int) Math.ceil(
                    (double) items.size() / PAGE_SIZE);

            int start = page * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, items.size());

            System.out.println("\nAvailable listings");
            System.out.println("Page " + (page + 1) + " of " + totalPages);

            for (int i = start; i < end; i++) {

                Item item = items.get(i);

                System.out.println(
                        (i - start + 1) + ") "
                                + item.getName()
                                + " - "
                                + item.getCostPerDay()
                                + " per day");
            }

            System.out.println("0) Back to menu");

            if (page > 0) {
                System.out.println("P) Previous page");
            }

            if (page < totalPages - 1) {
                System.out.println("N) Next page");
            }

            System.out.print("> ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                return;
            }

            if (choice.equalsIgnoreCase("N")
                    && page < totalPages - 1) {
                page++;
                continue;
            }

            if (choice.equalsIgnoreCase("P") && page > 0) {
                page--;
                continue;
            }

            try {
                int selected = Integer.parseInt(choice);

                if (selected < 1 || selected > end - start) {
                    System.out.println("Invalid item number.");
                    continue;
                }

                Item selectedItem =
                        items.get(start + selected - 1);

                System.out.println("\n=== Item details ===");
                System.out.println("Name: " + selectedItem.getName());
                System.out.println(
                        "Description: " + selectedItem.getDescription());
                System.out.println(
                        "Cost per day: " + selectedItem.getCostPerDay());

                System.out.print("\nRental duration in days: ");

                int rentalDays =
                        Integer.parseInt(scanner.nextLine().trim());

                rentalService.rentItem(
                        selectedItem.getId(),
                        owner.getId(),
                        rentalDays);

                System.out.println("Item rented successfully!");
                return;

            } catch (NumberFormatException e) {

                LOGGER.atWarn()
                        .addKeyValue("event", "INVALID_RENTAL_INPUT")
                        .addKeyValue("userId", owner.getId())
                        .log("User entered invalid rental input");

                System.out.println("Please enter a valid number.");

            } catch (IllegalArgumentException e) {

                LOGGER.atWarn()
                        .addKeyValue("event", "RENTAL_REQUEST_REJECTED")
                        .addKeyValue("userId", owner.getId())
                        .addKeyValue("reason", e.getMessage())
                        .log("Rental request was rejected");

                System.out.println(
                        "Unable to rent item: " + e.getMessage());
            }
        }
    }

    // Confirm a return

    private void confirmReturn() throws SQLException {

        System.out.println("\n=== Confirm a return ===");

        List<RentalDetails> rentals =
                rentalService.getActiveRentals(owner.getId());

        if (rentals.isEmpty()) {
            System.out.println("There are no active rentals.");
            return;
        }

        int page = 0;

        while (true) {

            int totalPages = (int) Math.ceil(
                    (double) rentals.size() / PAGE_SIZE);

            int start = page * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, rentals.size());

            System.out.println("\nActive rentals");
            System.out.println("Page " + (page + 1) + " of " + totalPages);

            for (int i = start; i < end; i++) {

                RentalDetails rental = rentals.get(i);

                System.out.println(
                        (i - start + 1) + ") "
                                + rental.getItemName()
                                + " - rented by "
                                + rental.getRenterUsername());
            }

            System.out.println("0) Back to menu");

            if (page > 0) {
                System.out.println("P) Previous page");
            }

            if (page < totalPages - 1) {
                System.out.println("N) Next page");
            }

            System.out.print("> ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("0")) {
                return;
            }

            if (choice.equalsIgnoreCase("N")
                    && page < totalPages - 1) {
                page++;
                continue;
            }

            if (choice.equalsIgnoreCase("P") && page > 0) {
                page--;
                continue;
            }

            try {
                int selected = Integer.parseInt(choice);

                if (selected < 1 || selected > end - start) {
                    System.out.println("Invalid rental number.");
                    continue;
                }

                RentalDetails rental =
                        rentals.get(start + selected - 1);

                System.out.println("\n=== Rental details ===");
                System.out.println("Item: " + rental.getItemName());
                System.out.println(
                        "Renter: " + rental.getRenterUsername());
                System.out.println(
                        "Start time: " + rental.getStartTime());
                System.out.println("Due date: " + rental.getDueDate());
                System.out.println(
                        "Status: " + rental.getStatus().name().toLowerCase());

                System.out.print("\nConfirm this return? (y/n): ");

                String confirmation =
                        scanner.nextLine().trim();

                if (confirmation.equalsIgnoreCase("y")) {

                    rentalService.returnItem(
                            rental.getRentalId(),
                            owner.getId());

                    System.out.println(
                            "Return confirmed successfully!");

                    return;

                } else {
                    System.out.println("Return not confirmed.");
                    return;
                }

            } catch (NumberFormatException e) {

                LOGGER.atWarn()
                        .addKeyValue("event", "INVALID_RETURN_CHOICE")
                        .addKeyValue("userId", owner.getId())
                        .log("User entered an invalid return choice");

                System.out.println("Please enter a valid number.");

            } catch (IllegalArgumentException e) {

                LOGGER.atWarn()
                        .addKeyValue("event", "RETURN_REQUEST_REJECTED")
                        .addKeyValue("userId", owner.getId())
                        .addKeyValue("reason", e.getMessage())
                        .log("Return request was rejected");

                System.out.println(
                        "Unable to confirm return: " + e.getMessage());
            }
        }
    }
}
