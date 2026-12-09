package com.rentaltracker.repository;

import com.rentaltracker.infrastructure.DatabaseConnection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.domain.User;
import com.rentaltracker.exception.DataMappingException;
import com.rentaltracker.exception.DatabaseConstraintException;
import com.rentaltracker.exception.RecordNotFoundException;

import java.time.LocalDateTime;
import java.util.List;

import java.sql.Statement;
import com.rentaltracker.exception.DatabaseOperationException;

class ItemRepositoryTest {

        @TempDir
        Path tempDir;

        private DatabaseConnection databaseConnection;
        private ItemRepository itemRepository;

        @BeforeEach
        void setUp() throws SQLException, IOException {

                String databasePath = tempDir.resolve("test.db").toString();

                databaseConnection = new DatabaseConnection("jdbc:sqlite:" + databasePath);

                databaseConnection.initializeDatabase();

                itemRepository = new ItemRepository(databaseConnection);
        }

        @Test
        void shouldSaveItem() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                User owner = new User(0, "George", null);

                userRepository.save(owner);

                User savedOwner = userRepository.findByUsername("George");

                Item item = new Item(
                                0,
                                savedOwner.getId(),
                                "Bicycle",
                                "Mountain bike",
                                500.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                Item savedItem = itemRepository.findById(itemId);

                assertNotNull(savedItem);
                assertEquals("Bicycle", savedItem.getName());
                assertEquals(savedOwner.getId(), savedItem.getOwnerId());
                assertEquals(500.0, savedItem.getCostPerDay());
                assertEquals(ItemStatus.AVAILABLE, savedItem.getStatus());
        }

        @Test
        void shouldReturnNullWhenItemDoesNotExist() throws SQLException {

                Item foundItem = itemRepository.findById(999);

                assertNull(foundItem);
        }

        @Test
        void shouldRejectItemWithNonExistentOwner() {

                Item item = new Item(
                                0,
                                999,
                                "Bicycle",
                                "Mountain bike",
                                500.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                assertThrows(
                                DatabaseConstraintException.class,
                                () -> itemRepository.save(item));
        }

        @Test
        void shouldFindAllItemsByOwnerId() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                User owner = new User(0, "George", null);
                userRepository.save(owner);

                User savedOwner = userRepository.findByUsername("George");

                Item firstItem = new Item(
                                0, savedOwner.getId(), "Bicycle", "Mountain bike",
                                500.0, ItemStatus.AVAILABLE, LocalDateTime.now());

                Item secondItem = new Item(
                                0, savedOwner.getId(), "Camera", "Digital camera",
                                800.0, ItemStatus.AVAILABLE, LocalDateTime.now());

                itemRepository.save(firstItem);
                itemRepository.save(secondItem);

                List<Item> items = itemRepository.findAllByOwnerId(savedOwner.getId());

                assertEquals(2, items.size());
                assertEquals("Bicycle", items.get(0).getName());
                assertEquals("Camera", items.get(1).getName());
        }

        @Test
        void shouldOnlyFindItemsBelongingToSpecifiedOwner() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                userRepository.save(new User(0, "George", null));
                userRepository.save(new User(0, "Peter", null));

                User george = userRepository.findByUsername("George");
                User peter = userRepository.findByUsername("Peter");

                Item georgeItem = new Item(
                                0, george.getId(), "Bicycle", "Mountain bike",
                                500.0, ItemStatus.AVAILABLE, LocalDateTime.now());

                Item peterItem = new Item(
                                0, peter.getId(), "Camera", "Digital camera",
                                800.0, ItemStatus.AVAILABLE, LocalDateTime.now());

                itemRepository.save(georgeItem);
                itemRepository.save(peterItem);

                List<Item> georgeItems = itemRepository.findAllByOwnerId(george.getId());

                assertEquals(1, georgeItems.size());
                assertEquals("Bicycle", georgeItems.get(0).getName());
        }

        @Test
        void shouldUpdateItemStatus() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                userRepository.save(new User(0, "George", null));

                User owner = userRepository.findByUsername("George");

                Item item = new Item(
                                0,
                                owner.getId(),
                                "Bicycle",
                                "Mountain bike",
                                500.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                itemRepository.updateStatus(itemId, ItemStatus.RENTED);

                Item updatedItem = itemRepository.findById(itemId);

                assertEquals(ItemStatus.RENTED, updatedItem.getStatus());
        }

        @Test
        void shouldThrowExceptionWhenUpdatingNonExistentItem() {

                assertThrows(
                                RecordNotFoundException.class,
                                () -> itemRepository.updateStatus(999, ItemStatus.AVAILABLE));
        }

        @Test
        void shouldRejectInvalidItemStatus() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                User user = new User(0, "george", null);
                userRepository.save(user);

                User savedUser = userRepository.findByUsername("george");

                try (Connection connection = databaseConnection.connect();
                                PreparedStatement statement = connection.prepareStatement("""
                                                INSERT INTO listed_items
                                                (owner_id, item_name, description, cost_per_day, status)
                                                VALUES (?, ?, ?, ?, ?)
                                                """)) {

                        statement.setInt(1, savedUser.getId());
                        statement.setString(2, "Camera");
                        statement.setString(3, "Digital camera");
                        statement.setDouble(4, 500);
                        statement.setString(5, "BROKEN");

                        assertThrows(SQLException.class, statement::executeUpdate);
                }
        }

        @Test
        void shouldRejectItemWithMissingName() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                userRepository.save(new User(0, "George", null));

                User owner = userRepository.findByUsername("George");

                Item item = new Item(
                                0,
                                owner.getId(),
                                null,
                                "Mountain bike",
                                500.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                assertThrows(
                                DatabaseConstraintException.class,
                                () -> itemRepository.save(item));
        }

        @Test
        void shouldConvertDatabaseFailureIntoDatabaseOperationException() throws SQLException {

                try (Connection connection = databaseConnection.connect();
                                Statement statement = connection.createStatement()) {

                        statement.execute("DROP TABLE listed_items");
                }

                assertThrows(
                                DatabaseOperationException.class,
                                () -> itemRepository.findById(1));
        }


@Test
void shouldFindAvailableItemsBelongingToOtherUsersOnly() throws SQLException {

        UserRepository userRepository = new UserRepository(databaseConnection);

        userRepository.save(new User(0, "George", null));
        userRepository.save(new User(0, "Peter", null));

        User george = userRepository.findByUsername("George");
        User peter = userRepository.findByUsername("Peter");

        Item georgeItem = new Item(
                        0, george.getId(), "Bicycle", "Mountain bike",
                        500.0, ItemStatus.AVAILABLE, LocalDateTime.now());

        Item peterItem = new Item(
                        0, peter.getId(), "Camera", "Digital camera",
                        800.0, ItemStatus.AVAILABLE, LocalDateTime.now());

        itemRepository.save(georgeItem);
        itemRepository.save(peterItem);

        List<Item> availableItems =
                        itemRepository.findAvailableItemsExcludingOwner(george.getId());

        assertEquals(1, availableItems.size());
        assertEquals("Camera", availableItems.get(0).getName());
        assertEquals(peter.getId(), availableItems.get(0).getOwnerId());
}



@Test
void shouldExcludeRentedAndDelistedItemsWhenBrowsingListings() throws SQLException {

        UserRepository userRepository = new UserRepository(databaseConnection);

        userRepository.save(new User(0, "George", null));
        userRepository.save(new User(0, "Peter", null));

        User george = userRepository.findByUsername("George");
        User peter = userRepository.findByUsername("Peter");

        Item availableItem = new Item(
                        0, peter.getId(), "Camera", "Digital camera",
                        800.0, ItemStatus.AVAILABLE, LocalDateTime.now());

        Item rentedItem = new Item(
                        0, peter.getId(), "Bicycle", "Mountain bike",
                        500.0, ItemStatus.RENTED, LocalDateTime.now());

        Item delistedItem = new Item(
                        0, peter.getId(), "Tent", "Camping tent",
                        600.0, ItemStatus.UNLISTED, LocalDateTime.now());

        itemRepository.save(availableItem);
        itemRepository.save(rentedItem);
        itemRepository.save(delistedItem);

        List<Item> availableItems =
                        itemRepository.findAvailableItemsExcludingOwner(george.getId());

        assertEquals(1, availableItems.size());
        assertEquals("Camera", availableItems.get(0).getName());
        assertEquals(ItemStatus.AVAILABLE, availableItems.get(0).getStatus());
}


}