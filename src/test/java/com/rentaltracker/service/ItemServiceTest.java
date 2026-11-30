
package com.rentaltracker.service;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.domain.User;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.infrastructure.DatabaseConnection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import com.rentaltracker.domain.Rental;
import com.rentaltracker.domain.RentalStatus;
import java.time.LocalDateTime;

class ItemServiceTest {

        @TempDir
        Path tempDir;

        private DatabaseConnection databaseConnection;
        private ItemRepository itemRepository;
        private RentalRepository rentalRepository;
        private ItemService itemService;
        private int ownerId;

        @BeforeEach
        void setUp() throws Exception {
                String databaseUrl = "jdbc:sqlite:"
                                + tempDir.resolve("test.db").toAbsolutePath();

                databaseConnection = new DatabaseConnection(databaseUrl);
                databaseConnection.initializeDatabase();

                itemRepository = new ItemRepository(databaseConnection);
                rentalRepository = new RentalRepository(databaseConnection);

                UserRepository userRepository = new UserRepository(databaseConnection);

                userRepository.save(new User(0, "owner", null));
                ownerId = userRepository.findByUsername("owner").getId();

                itemService = new ItemService(itemRepository, rentalRepository);
        }

        private int createItem(String name, ItemStatus status) {
                Item item = new Item(
                                0,
                                ownerId,
                                name,
                                "Test description",
                                500.0,
                                status,
                                LocalDateTime.now());

                return itemRepository.save(item);
        }

        @Test
        void shouldCreateItem() throws Exception {
                int itemId = itemService.createItem(
                                ownerId, "Bicycle", "Mountain bike", 500.0);

                Item item = itemRepository.findById(itemId);

                assertNotNull(item);
                assertEquals("Bicycle", item.getName());
                assertEquals(ItemStatus.AVAILABLE, item.getStatus());
        }

        @Test
        void shouldRejectBlankItemName() {
                assertThrows(IllegalArgumentException.class,
                                () -> itemService.createItem(ownerId, " ", "Description", 500));
        }

        @Test
        void shouldRejectNullItemName() {
                assertThrows(IllegalArgumentException.class,
                                () -> itemService.createItem(ownerId, null, "Description", 500));
        }

        @Test
        void shouldRejectZeroOrNegativeCost() {
                assertThrows(IllegalArgumentException.class,
                                () -> itemService.createItem(ownerId, "Bicycle", "Description", 0));

                assertThrows(IllegalArgumentException.class,
                                () -> itemService.createItem(ownerId, "Bicycle", "Description", -10));
        }

        @Test
        void shouldGetOwnerInventory() throws Exception {
                createItem("Bicycle", ItemStatus.AVAILABLE);
                createItem("Drill", ItemStatus.UNLISTED);

                List<Item> items = itemService.getOwnerInventory(ownerId);

                assertEquals(2, items.size());
        }

        @Test
        void shouldGetOnlyAvailableItems() throws Exception {
                createItem("Bicycle", ItemStatus.AVAILABLE);
                createItem("Drill", ItemStatus.UNLISTED);
                createItem("Ladder", ItemStatus.RENTED);

                List<Item> items = itemService.getAvailableItems(ownerId);

                assertEquals(1, items.size());
                assertEquals("Bicycle", items.get(0).getName());
        }

        @Test
        void shouldDelistAvailableItem() throws Exception {
                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                itemService.delistItem(itemId, ownerId);

                assertEquals(ItemStatus.UNLISTED,
                                itemRepository.findById(itemId).getStatus());
        }

        @Test
        void shouldRejectDelistingMissingItem() {
                assertThrows(IllegalArgumentException.class,
                                () -> itemService.delistItem(999, ownerId));
        }

        @Test
        void shouldRejectDelistingAnotherOwnersItem() throws Exception {
                UserRepository userRepository = new UserRepository(databaseConnection);

                userRepository.save(new User(0, "another", null));
                int anotherOwnerId = userRepository.findByUsername("another").getId();

                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                assertThrows(IllegalArgumentException.class,
                                () -> itemService.delistItem(itemId, anotherOwnerId));
        }

        @Test
        void shouldRejectDelistingAlreadyUnlistedItem() {
                int itemId = createItem("Bicycle", ItemStatus.UNLISTED);

                assertThrows(IllegalArgumentException.class,
                                () -> itemService.delistItem(itemId, ownerId));
        }

        @Test
        void shouldRelistUnlistedItem() throws Exception {
                int itemId = createItem("Bicycle", ItemStatus.UNLISTED);

                itemService.relistItem(itemId, ownerId);

                assertEquals(ItemStatus.AVAILABLE,
                                itemRepository.findById(itemId).getStatus());
        }

        @Test
        void shouldRejectRelistingMissingItem() {
                assertThrows(IllegalArgumentException.class,
                                () -> itemService.relistItem(999, ownerId));
        }

        @Test
        void shouldRejectRelistingAnotherOwnersItem() throws Exception {
                UserRepository userRepository = new UserRepository(databaseConnection);

                userRepository.save(new User(0, "another", null));
                int anotherOwnerId = userRepository.findByUsername("another").getId();

                int itemId = createItem("Bicycle", ItemStatus.UNLISTED);

                assertThrows(IllegalArgumentException.class,
                                () -> itemService.relistItem(itemId, anotherOwnerId));
        }

        @Test
        void shouldRejectRelistingAvailableItem() {
                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                assertThrows(IllegalArgumentException.class,
                                () -> itemService.relistItem(itemId, ownerId));
        }

        @Test
        void shouldRejectRelistingItemWithActiveRental() throws Exception {

                int itemId = createItem("Bicycle", ItemStatus.UNLISTED);

                RentalRepository rentalRepository = new RentalRepository(databaseConnection);

                UserRepository userRepository = new UserRepository(databaseConnection);

                userRepository.save(new User(0, "renter", null));
                int renterId = userRepository.findByUsername("renter").getId();

                Rental rental = new Rental(
                                0,
                                itemId,
                                renterId,
                                LocalDateTime.now(),
                                LocalDateTime.now().plusDays(3),
                                null,
                                RentalStatus.ACTIVE);

                rentalRepository.save(rental);

                assertThrows(IllegalArgumentException.class,
                                () -> itemService.relistItem(itemId, ownerId));

                assertEquals(ItemStatus.UNLISTED,
                                itemRepository.findById(itemId).getStatus());
        }

}
