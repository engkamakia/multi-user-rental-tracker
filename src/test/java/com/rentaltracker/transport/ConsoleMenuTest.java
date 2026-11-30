
package com.rentaltracker.transport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rentaltracker.domain.User;
import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.service.ItemService;
import com.rentaltracker.service.RentalService;

class ConsoleMenuTest {

        private ByteArrayOutputStream output;
        private PrintStream originalOutput;

        @TempDir
        private Path tempDir;

        private DatabaseConnection databaseConnection;
        private ItemService itemService;
        private User owner;

        @BeforeEach
        void setUp() throws Exception {

                output = new ByteArrayOutputStream();
                originalOutput = System.out;
                System.setOut(new PrintStream(output));

                String databaseUrl = "jdbc:sqlite:"
                                + tempDir.resolve("test.db").toAbsolutePath();

                databaseConnection = new DatabaseConnection(databaseUrl);
                databaseConnection.initializeDatabase();

                UserRepository userRepository = new UserRepository(databaseConnection);
                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                userRepository.save(new User(0, "George", null));
                owner = userRepository.findByUsername("George");

                RentalRepository rentalRepository = new RentalRepository(databaseConnection);

                itemService = new ItemService(
                                itemRepository,
                                rentalRepository);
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

        @Test
        void shouldListItemSuccessfully() {

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("1\nDrill\nElectric drill\n500\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                assertTrue(output.toString().contains(
                                "Item listed successfully!"));

                assertTrue(output.toString().contains("Goodbye!"));
        }

        @Test
        void shouldRejectInvalidItemCost() {

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("1\nDrill\nElectric drill\nabc\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                assertTrue(output.toString().contains(
                                "Please enter a valid amount."));
        }

        @Test
        void shouldRejectItemWithEmptyName() {

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("1\n\nSome description\n500\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                assertTrue(output.toString().contains(
                                "Unable to list item: Item name is required."));
        }

        @Test
        void shouldDisplayMessageWhenInventoryIsEmpty() {

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("2\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                assertTrue(output.toString().contains(
                                "You have not listed any items yet."));
        }

        @Test
        void shouldDisplayListedItemInInventory() {

                itemService.createItem(
                                owner.getId(),
                                "Ladder",
                                "Wooden ladder",
                                300);

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("2\n0\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                assertTrue(output.toString().contains("Ladder"));
                assertTrue(output.toString().contains("available"));
                assertTrue(output.toString().contains("Page 1 of 1"));
        }

        @Test
        void shouldDisplayItemDetails() {

                itemService.createItem(
                                owner.getId(),
                                "Ladder",
                                "Wooden ladder",
                                300);

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("2\n1\n0\n\n0\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                String result = output.toString();

                assertTrue(result.contains("=== Item details ==="));
                assertTrue(result.contains("Name: Ladder"));
                assertTrue(result.contains("Description: Wooden ladder"));
                assertTrue(result.contains("Cost per day: 300.0"));
                assertTrue(result.contains("Owner: George"));
        }

        @Test
        void shouldDelistItemFromInventory() throws Exception {

                int itemId = itemService.createItem(
                                owner.getId(),
                                "Ladder",
                                "Wooden ladder",
                                300);

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("2\n1\n1\n\n0\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                assertTrue(output.toString().contains(
                                "Item delisted successfully!"));

                assertTrue(output.toString().contains("unlisted"));
        }

        @Test
        void shouldRelistUnlistedItemFromInventory() throws Exception {

                int itemId = itemService.createItem(
                                owner.getId(),
                                "Ladder",
                                "Wooden ladder",
                                300);

                itemService.delistItem(itemId, owner.getId());

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("2\n1\n1\n\n0\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                assertTrue(output.toString().contains(
                                "Item relisted successfully!"));

                assertTrue(output.toString().contains("available"));
        }

        @Test
        void shouldDisplayMessageWhenNoItemsAreAvailableForRent() {

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("3\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                assertTrue(output.toString().contains(
                                "There are no available items to rent."));
        }

        @Test
        void shouldRecordRentalSuccessfully() throws Exception {

                itemService.createItem(
                                owner.getId(),
                                "Ladder",
                                "Wooden ladder",
                                300);

                com.rentaltracker.service.RentalService rentalService = new com.rentaltracker.service.RentalService(
                                databaseConnection,
                                new com.rentaltracker.repository.RentalRepository(databaseConnection),
                                new ItemRepository(databaseConnection),
                                new UserRepository(databaseConnection));

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("3\n1\nTestRenter\n3\n5\n"),
                                owner,
                                itemService,
                                rentalService);

                menu.run();

                assertTrue(output.toString().contains(
                                "Rental recorded successfully!"));
        }

        @Test
        void shouldDisplayMessageWhenThereAreNoActiveRentals() throws Exception {

                com.rentaltracker.service.RentalService rentalService = new com.rentaltracker.service.RentalService(
                                databaseConnection,
                                new com.rentaltracker.repository.RentalRepository(databaseConnection),
                                new ItemRepository(databaseConnection),
                                new UserRepository(databaseConnection));

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("4\n5\n"),
                                owner,
                                itemService,
                                rentalService);

                menu.run();

                assertTrue(output.toString().contains(
                                "There are no active rentals."));
        }

        @Test
        void shouldDisplayMultiplePagesOfActiveRentals() throws Exception {

                RentalService rentalService = new RentalService(
                                databaseConnection,
                                new RentalRepository(databaseConnection),
                                new ItemRepository(databaseConnection),
                                new UserRepository(databaseConnection));

                // Create seven items and rent each one.
                for (int i = 1; i <= 7; i++) {

                        int itemId = itemService.createItem(
                                        owner.getId(),
                                        "ActiveItem" + i,
                                        "Test item",
                                        100);

                        rentalService.rentItem(
                                        itemId,
                                        owner.getId(),
                                        "TestRenter",
                                        3);
                }

                // Open active rentals and move to the second page.
                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("4\nN\n0\n5\n"),
                                owner,
                                itemService,
                                rentalService);

                menu.run();

                String result = output.toString();

                assertTrue(result.contains("Page 1 of 2"));
                assertTrue(result.contains("Page 2 of 2"));
                assertTrue(result.contains("ActiveItem7"));
        }

        @Test
        void shouldConfirmRentalReturnSuccessfully() throws Exception {

                int itemId = itemService.createItem(
                                owner.getId(),
                                "Ladder",
                                "Wooden ladder",
                                300);

                com.rentaltracker.repository.RentalRepository rentalRepository = new com.rentaltracker.repository.RentalRepository(
                                databaseConnection);

                com.rentaltracker.repository.UserRepository userRepository = new com.rentaltracker.repository.UserRepository(
                                databaseConnection);

                com.rentaltracker.service.RentalService rentalService = new com.rentaltracker.service.RentalService(
                                databaseConnection,
                                rentalRepository,
                                new ItemRepository(databaseConnection),
                                userRepository);

                rentalService.rentItem(
                                itemId,
                                owner.getId(),
                                "TestRenter",
                                3);

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("4\n1\ny\n5\n"),
                                owner,
                                itemService,
                                rentalService);

                menu.run();

                assertTrue(output.toString().contains(
                                "Return confirmed successfully!"));
        }

        @Test
        void shouldNotConfirmReturnWhenUserChoosesNo() throws Exception {

                int itemId = itemService.createItem(
                                owner.getId(),
                                "Ladder",
                                "Wooden ladder",
                                300);

                com.rentaltracker.repository.RentalRepository rentalRepository = new com.rentaltracker.repository.RentalRepository(
                                databaseConnection);

                com.rentaltracker.repository.UserRepository userRepository = new com.rentaltracker.repository.UserRepository(
                                databaseConnection);

                com.rentaltracker.service.RentalService rentalService = new com.rentaltracker.service.RentalService(
                                databaseConnection,
                                rentalRepository,
                                new ItemRepository(databaseConnection),
                                userRepository);

                rentalService.rentItem(
                                itemId,
                                owner.getId(),
                                "TestRenter",
                                3);

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("4\n1\nn\n5\n"),
                                owner,
                                itemService,
                                rentalService);

                menu.run();

                assertTrue(output.toString().contains(
                                "Return not confirmed."));

                assertEquals(
                                com.rentaltracker.domain.RentalStatus.ACTIVE,
                                rentalRepository.findAllActiveRentalDetailsByOwnerId(owner.getId())
                                                .get(0).getStatus());
        }

        @Test
        void shouldDisplayMultiplePagesOfInventory() throws Exception {

                for (int i = 1; i <= 7; i++) {
                        itemService.createItem(
                                        owner.getId(),
                                        "InventoryItem" + i,
                                        "Test item",
                                        100);
                }

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("2\nN\n0\n5\n"),
                                owner,
                                itemService,
                                null);

                menu.run();

                String result = output.toString();

                assertTrue(result.contains("Page 1 of 2"));
                assertTrue(result.contains("Page 2 of 2"));
                assertTrue(result.contains("InventoryItem7"));
        }

        @Test
        void shouldDisplayMultiplePagesOfAvailableItems() throws Exception {

                for (int i = 1; i <= 7; i++) {
                        itemService.createItem(
                                        owner.getId(),
                                        "AvailableItem" + i,
                                        "Test item",
                                        100);
                }

                RentalService rentalService = new RentalService(
                                databaseConnection,
                                new RentalRepository(databaseConnection),
                                new ItemRepository(databaseConnection),
                                new UserRepository(databaseConnection));

                ConsoleMenu menu = new ConsoleMenu(
                                new Scanner("3\nN\n0\n5\n"),
                                owner,
                                itemService,
                                rentalService);

                menu.run();

                String result = output.toString();

                assertTrue(result.contains("Page 1 of 2"));
                assertTrue(result.contains("Page 2 of 2"));
                assertTrue(result.contains("AvailableItem7"));
        }

}
