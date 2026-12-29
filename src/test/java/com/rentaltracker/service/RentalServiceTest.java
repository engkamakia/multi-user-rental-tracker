
package com.rentaltracker.service;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.domain.Rental;
import com.rentaltracker.domain.RentalDetails;
import com.rentaltracker.domain.RentalStatus;
import com.rentaltracker.domain.User;

import com.rentaltracker.infrastructure.DatabaseConnection;

import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.RentalTransactionRepository;
import com.rentaltracker.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;

class RentalServiceTest {

        @TempDir
        Path tempDir;

        private DatabaseConnection databaseConnection;
        private ItemRepository itemRepository;
        private RentalRepository rentalRepository;
        private UserRepository userRepository;
        private RentalTransactionRepository rentalTransactionRepository;
        private RentalService rentalService;

        private int ownerId;
        private int renterId;

        @BeforeEach
        void setUp() throws Exception {

                String databaseUrl = "jdbc:sqlite:"
                                + tempDir.resolve("test.db").toAbsolutePath();

                databaseConnection = new DatabaseConnection(databaseUrl);
                databaseConnection.initializeDatabase();

                itemRepository = new ItemRepository(databaseConnection);
                rentalRepository = new RentalRepository(databaseConnection);
                userRepository = new UserRepository(databaseConnection);

                rentalTransactionRepository = new RentalTransactionRepository(
                                databaseConnection,
                                rentalRepository,
                                itemRepository);

                // Create the item owner.
                userRepository.save(new User(0, "owner", null));
                ownerId = userRepository.findByUsername("owner").getId();

                // Create the user who will rent items.
                userRepository.save(new User(0, "renter", null));
                renterId = userRepository.findByUsername("renter").getId();

                rentalService = new RentalService(
                                rentalRepository,
                                itemRepository,
                                rentalTransactionRepository);
        }

        // Create an item belonging to the owner.
        private int createItem(String name, ItemStatus status) {

                return createItemForOwner(ownerId, name, status);
        }

        // Create an item belonging to a specified user.
        private int createItemForOwner(
                        int itemOwnerId,
                        String name,
                        ItemStatus status) {

                Item item = new Item(
                                0,
                                itemOwnerId,
                                name,
                                "Test description",
                                500.0,
                                status,
                                LocalDateTime.now());

                return itemRepository.save(item);
        }

        @Test
        void shouldRentAvailableItem() throws Exception {

                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                int rentalId = rentalService.rentItem(itemId, renterId, 3);

                Rental rental = rentalRepository.findById(rentalId);
                Item item = itemRepository.findById(itemId);

                assertNotNull(rental);
                assertEquals(RentalStatus.ACTIVE, rental.getStatus());
                assertEquals(renterId, rental.getRenterId());
                assertEquals(ItemStatus.RENTED, item.getStatus());
        }

        @Test
        void shouldCalculateRentalDueDate() throws Exception {

                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                int rentalId = rentalService.rentItem(itemId, renterId, 3);

                Rental rental = rentalRepository.findById(rentalId);

                assertEquals(
                                rental.getStartTime().plusDays(3),
                                rental.getDueDate());
        }

        @Test
        void shouldRejectMissingItem() {

                assertThrows(
                                IllegalArgumentException.class,
                                () -> rentalService.rentItem(999, renterId, 3));
        }

        @Test
        void shouldRejectRentingOwnItem() {

                // The renter also owns this item.
                int itemId = createItemForOwner(
                                renterId,
                                "My Bicycle",
                                ItemStatus.AVAILABLE);

                assertThrows(
                                IllegalArgumentException.class,
                                () -> rentalService.rentItem(itemId, renterId, 3));
        }

        @Test
        void shouldRejectUnavailableItem() {

                int itemId = createItem("Bicycle", ItemStatus.UNLISTED);

                assertThrows(
                                IllegalArgumentException.class,
                                () -> rentalService.rentItem(itemId, renterId, 3));
        }

        @Test
        void shouldRejectZeroOrNegativeRentalDays() throws Exception {

                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                assertThrows(
                                IllegalArgumentException.class,
                                () -> rentalService.rentItem(itemId, renterId, 0));

                assertThrows(
                                IllegalArgumentException.class,
                                () -> rentalService.rentItem(itemId, renterId, -2));
        }

        @Test
        void shouldReturnRentalAndMakeItemAvailable() throws Exception {

                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                int rentalId = rentalService.rentItem(itemId, renterId, 3);

                rentalService.returnItem(rentalId, ownerId);

                Rental rental = rentalRepository.findById(rentalId);
                Item item = itemRepository.findById(itemId);

                assertEquals(RentalStatus.CLOSED, rental.getStatus());
                assertNotNull(rental.getReturnedAt());
                assertEquals(ItemStatus.AVAILABLE, item.getStatus());
        }

        @Test
        void shouldKeepDelistedItemUnlistedAfterReturn() throws Exception {

                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                int rentalId = rentalService.rentItem(itemId, renterId, 3);

                itemRepository.updateStatus(itemId, ItemStatus.UNLISTED);

                rentalService.returnItem(rentalId, ownerId);

                Item item = itemRepository.findById(itemId);

                assertEquals(ItemStatus.UNLISTED, item.getStatus());
        }

        @Test
        void shouldRejectReturningMissingRental() {

                assertThrows(
                                IllegalArgumentException.class,
                                () -> rentalService.returnItem(999, ownerId));
        }

        @Test
        void shouldRejectReturningAlreadyClosedRental() throws Exception {

                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                int rentalId = rentalService.rentItem(itemId, renterId, 3);

                rentalService.returnItem(rentalId, ownerId);

                assertThrows(
                                IllegalArgumentException.class,
                                () -> rentalService.returnItem(rentalId, ownerId));
        }

        @Test
        void shouldRejectAnotherOwnerConfirmingReturn() throws Exception {

                int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

                int rentalId = rentalService.rentItem(itemId, renterId, 3);

                // Create another user who does not own the item.
                userRepository.save(new User(0, "anotherOwner", null));

                int anotherOwnerId = userRepository.findByUsername("anotherOwner").getId();

                assertThrows(
                                IllegalArgumentException.class,
                                () -> rentalService.returnItem(rentalId, anotherOwnerId));

                // The rental must remain active.
                Rental rental = rentalRepository.findById(rentalId);
                assertEquals(RentalStatus.ACTIVE, rental.getStatus());

                // The item must remain rented.
                Item item = itemRepository.findById(itemId);
                assertEquals(ItemStatus.RENTED, item.getStatus());
        }

        @Test
        void shouldGetActiveRentalsForOwner() throws Exception {

                int firstItemId = createItem("Bicycle", ItemStatus.AVAILABLE);
                int secondItemId = createItem("Drill", ItemStatus.AVAILABLE);

                rentalService.rentItem(firstItemId, renterId, 3);
                rentalService.rentItem(secondItemId, renterId, 5);

                List<RentalDetails> rentals = rentalService.getActiveRentals(ownerId);

                assertEquals(2, rentals.size());
        }

        @Test
        void shouldLogSuccessfulRentalCreation() throws Exception {

                Logger logger = (Logger) LoggerFactory.getLogger(
                                RentalService.class);

                ListAppender<ILoggingEvent> listAppender = new ListAppender<>();

                listAppender.start();
                logger.addAppender(listAppender);

                try {
                        int itemId = createItem(
                                        "Bicycle",
                                        ItemStatus.AVAILABLE);

                        int rentalId = rentalService.rentItem(
                                        itemId,
                                        renterId,
                                        3);

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("event")
                                                                                        && pair.value.equals(
                                                                                                        "RENTAL_CREATED"))));

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("rentalId")
                                                                                        && pair.value.equals(
                                                                                                        rentalId))));

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("itemId")
                                                                                        && pair.value.equals(itemId))));

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("renterId")
                                                                                        && pair.value.equals(
                                                                                                        renterId))));

                } finally {
                        logger.detachAppender(listAppender);
                        listAppender.stop();
                }
        }

        @Test
        void shouldLogSuccessfulRentalReturn() throws Exception {

                Logger logger = (Logger) LoggerFactory.getLogger(
                                RentalService.class);

                ListAppender<ILoggingEvent> listAppender = new ListAppender<>();

                listAppender.start();
                logger.addAppender(listAppender);

                try {
                        int itemId = createItem(
                                        "Bicycle",
                                        ItemStatus.AVAILABLE);

                        int rentalId = rentalService.rentItem(
                                        itemId,
                                        renterId,
                                        3);

                        listAppender.list.clear();

                        rentalService.returnItem(rentalId, ownerId);

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("event")
                                                                                        && pair.value.equals(
                                                                                                        "RETURN_CONFIRMED"))));

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("rentalId")
                                                                                        && pair.value.equals(
                                                                                                        rentalId))));

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("itemId")
                                                                                        && pair.value.equals(itemId))));

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("ownerId")
                                                                                        && pair.value.equals(
                                                                                                        ownerId))));

                } finally {
                        logger.detachAppender(listAppender);
                        listAppender.stop();
                }
        }

        @Test
        void shouldLogRentalOwnershipViolationAtWarnLevelWithoutPassword()
                        throws Exception {

                Logger logger = (Logger) LoggerFactory.getLogger(RentalService.class);

                ListAppender<ILoggingEvent> listAppender = new ListAppender<>();

                listAppender.start();
                logger.addAppender(listAppender);

                try {
                        // Create an item owned by the renter.
                        int itemId = createItemForOwner(
                                        renterId,
                                        "My Bicycle",
                                        ItemStatus.AVAILABLE);

                        // The renter must not be allowed to rent their own item.
                        assertThrows(
                                        IllegalArgumentException.class,
                                        () -> rentalService.rentItem(itemId, renterId, 3));

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getLevel() == Level.WARN
                                                                        && event.getKeyValuePairs().stream()
                                                                                        .anyMatch(pair -> pair.key
                                                                                                        .equals("event")
                                                                                                        && pair.value.equals(
                                                                                                                        "RENTAL_OWNERSHIP_VIOLATION"))),
                                        "Expected rental ownership violation to be logged at WARN level.");

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("recordId")
                                                                                        && pair.value.equals(itemId))),
                                        "Expected item ID to be included in the structured log.");

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("userId")
                                                                                        && pair.value.equals(
                                                                                                        renterId))),
                                        "Expected renter ID to be included in the structured log.");

                        assertTrue(
                                        listAppender.list.stream()
                                                        .anyMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.equals("reason")
                                                                                        && pair.value.equals(
                                                                                                        "You cannot rent your own item."))),
                                        "Expected the rejection reason to be included in the structured log.");

                        assertTrue(
                                        listAppender.list.stream()
                                                        .noneMatch(event -> event.getKeyValuePairs().stream()
                                                                        .anyMatch(pair -> pair.key.toLowerCase()
                                                                                        .contains("password"))),
                                        "Password information must never appear in the structured log.");

                } finally {
                        logger.detachAppender(listAppender);
                        listAppender.stop();
                }
        }
}
