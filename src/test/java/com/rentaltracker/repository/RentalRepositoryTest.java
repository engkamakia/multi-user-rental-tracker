package com.rentaltracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.domain.Rental;
import com.rentaltracker.domain.RentalDetails;
import com.rentaltracker.domain.RentalStatus;
import com.rentaltracker.domain.User;
import com.rentaltracker.infrastructure.DatabaseConnection;

class RentalRepositoryTest {

        @TempDir
        Path tempDir;

        private DatabaseConnection databaseConnection;
        private RentalRepository rentalRepository;

        @BeforeEach
        void setUp() throws SQLException, IOException {

                String databasePath = tempDir.resolve("test.db").toString();

                databaseConnection = new DatabaseConnection("jdbc:sqlite:" + databasePath);

                databaseConnection.initializeDatabase();

                rentalRepository = new RentalRepository(databaseConnection);
        }

        @Test
        void shouldSaveRental() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                // Create the owner
                userRepository.save(new User(0, "George", null));

                User owner = userRepository.findByUsername("George");

                // Create the renter
                userRepository.save(new User(0, "Peter", null));

                User renter = userRepository.findByUsername("Peter");

                // Create the item
                Item item = new Item(
                                0,
                                owner.getId(),
                                "Bicycle",
                                "Mountain bike",
                                500.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                // Create the rental
                LocalDateTime startTime = LocalDateTime.now();
                LocalDateTime dueDate = startTime.plusDays(3);

                Rental rental = new Rental(
                                0,
                                itemId,
                                renter.getId(),
                                startTime,
                                dueDate,
                                null,
                                RentalStatus.ACTIVE);

                int rentalId = rentalRepository.save(rental);

                assertTrue(rentalId > 0);
        }

        @Test
        void shouldFindRentalById() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                userRepository.save(new User(0, "George", null));
                userRepository.save(new User(0, "Peter", null));

                User owner = userRepository.findByUsername("George");
                User renter = userRepository.findByUsername("Peter");

                Item item = new Item(
                                0,
                                owner.getId(),
                                "Bicycle",
                                "Mountain bike",
                                500.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                LocalDateTime startTime = LocalDateTime.now();
                LocalDateTime dueDate = startTime.plusDays(3);

                Rental rental = new Rental(
                                0,
                                itemId,
                                renter.getId(),
                                startTime,
                                dueDate,
                                null,
                                RentalStatus.ACTIVE);

                int rentalId = rentalRepository.save(rental);

                Rental foundRental = rentalRepository.findById(rentalId);

                assertNotNull(foundRental);
                assertEquals(rentalId, foundRental.getId());
                assertEquals(itemId, foundRental.getItemId());
                assertEquals(renter.getId(), foundRental.getRenterId());
                assertEquals(RentalStatus.ACTIVE, foundRental.getStatus());
                assertNull(foundRental.getReturnedAt());
        }

        @Test
        void shouldReturnNullWhenRentalDoesNotExist() throws SQLException {

                Rental foundRental = rentalRepository.findById(999);

                assertNull(foundRental);
        }

        @Test
        void shouldFindActiveRentalByItemId() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                userRepository.save(new User(0, "George", null));
                userRepository.save(new User(0, "Peter", null));

                User owner = userRepository.findByUsername("George");
                User renter = userRepository.findByUsername("Peter");

                Item item = new Item(
                                0,
                                owner.getId(),
                                "Bicycle",
                                "Mountain bike",
                                500.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                LocalDateTime startTime = LocalDateTime.now();
                LocalDateTime dueDate = startTime.plusDays(3);

                Rental rental = new Rental(
                                0,
                                itemId,
                                renter.getId(),
                                startTime,
                                dueDate,
                                null,
                                RentalStatus.ACTIVE);

                rentalRepository.save(rental);

                Rental activeRental = rentalRepository.findActiveByItemId(itemId);

                assertNotNull(activeRental);
                assertEquals(itemId, activeRental.getItemId());
                assertEquals(renter.getId(), activeRental.getRenterId());
                assertEquals(RentalStatus.ACTIVE, activeRental.getStatus());
        }

        @Test
        void shouldReturnNullWhenItemHasNoActiveRental() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                ItemRepository itemRepository = new ItemRepository(databaseConnection);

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

                Rental activeRental = rentalRepository.findActiveByItemId(itemId);

                assertNull(activeRental);
        }

        @Test
        void shouldCloseActiveRental() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);
                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                User owner = new User(0, "George", LocalDateTime.now());
                userRepository.save(owner);
                owner = userRepository.findByUsername("George");

                User renter = new User(0, "Peter", LocalDateTime.now());
                userRepository.save(renter);
                renter = userRepository.findByUsername("Peter");

                Item item = new Item(
                                0, owner.getId(), "Bicycle", "Mountain bicycle",
                                500, ItemStatus.AVAILABLE, LocalDateTime.now());

                int itemId = itemRepository.save(item);

                LocalDateTime startTime = LocalDateTime.now();

                Rental rental = new Rental(
                                0, itemId, renter.getId(),
                                startTime, startTime.plusDays(3),
                                null, RentalStatus.ACTIVE);

                int rentalId = rentalRepository.save(rental);

                rentalRepository.closeRental(rentalId);

                Rental closedRental = rentalRepository.findById(rentalId);

                assertNotNull(closedRental);
                assertEquals(RentalStatus.CLOSED, closedRental.getStatus());
                assertNotNull(closedRental.getReturnedAt());
        }

        @Test
        void shouldThrowExceptionWhenClosingNonExistentRental() {

                assertThrows(SQLException.class, () -> {
                        rentalRepository.closeRental(999);
                });
        }

        @Test
        void shouldFindAllActiveRentalsByOwnerId() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);
                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                User owner = new User(0, "George", LocalDateTime.now());
                userRepository.save(owner);
                owner = userRepository.findByUsername("George");

                User renter = new User(0, "Peter", LocalDateTime.now());
                userRepository.save(renter);
                renter = userRepository.findByUsername("Peter");

                Item bicycle = new Item(
                                0, owner.getId(), "Bicycle", "Mountain bicycle",
                                500, ItemStatus.AVAILABLE, LocalDateTime.now());

                int bicycleId = itemRepository.save(bicycle);

                LocalDateTime startTime = LocalDateTime.now();

                Rental rental = new Rental(
                                0, bicycleId, renter.getId(),
                                startTime, startTime.plusDays(3),
                                null, RentalStatus.ACTIVE);

                rentalRepository.save(rental);

                List<Rental> rentals = rentalRepository.findAllActiveByOwnerId(owner.getId());

                assertEquals(1, rentals.size());
                assertEquals(bicycleId, rentals.get(0).getItemId());
                assertEquals(renter.getId(), rentals.get(0).getRenterId());
                assertEquals(RentalStatus.ACTIVE, rentals.get(0).getStatus());

                User anotherOwner = new User(0, "James", LocalDateTime.now());
                userRepository.save(anotherOwner);
                anotherOwner = userRepository.findByUsername("James");

                List<Rental> otherRentals = rentalRepository.findAllActiveByOwnerId(anotherOwner.getId());

                assertTrue(otherRentals.isEmpty());
        }

        @Test
        void shouldSortActiveRentalsByDueDate() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);
                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                User owner = new User(0, "George", LocalDateTime.now());
                userRepository.save(owner);
                owner = userRepository.findByUsername("George");

                User renter = new User(0, "Peter", LocalDateTime.now());
                userRepository.save(renter);
                renter = userRepository.findByUsername("Peter");

                Item bicycle = new Item(
                                0, owner.getId(), "Bicycle", "Mountain bicycle",
                                500, ItemStatus.AVAILABLE, LocalDateTime.now());

                Item camera = new Item(
                                0, owner.getId(), "Camera", "Digital camera",
                                300, ItemStatus.AVAILABLE, LocalDateTime.now());

                int bicycleId = itemRepository.save(bicycle);
                int cameraId = itemRepository.save(camera);

                LocalDateTime now = LocalDateTime.now();

                Rental bicycleRental = new Rental(
                                0, bicycleId, renter.getId(),
                                now, now.plusDays(5), null, RentalStatus.ACTIVE);

                Rental cameraRental = new Rental(
                                0, cameraId, renter.getId(),
                                now, now.plusDays(2), null, RentalStatus.ACTIVE);

                rentalRepository.save(bicycleRental);
                rentalRepository.save(cameraRental);

                List<Rental> rentals = rentalRepository.findAllActiveByOwnerId(owner.getId());

                assertEquals(2, rentals.size());

                assertEquals(cameraId, rentals.get(0).getItemId());
                assertEquals(bicycleId, rentals.get(1).getItemId());
        }

        @Test
        void shouldFindActiveRentalDetailsByOwnerId() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);
                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                User owner = new User(0, "George", LocalDateTime.now());
                userRepository.save(owner);
                owner = userRepository.findByUsername("George");

                User renter = new User(0, "Peter", LocalDateTime.now());
                userRepository.save(renter);
                renter = userRepository.findByUsername("Peter");

                Item bicycle = new Item(
                                0, owner.getId(), "Bicycle", "Mountain bicycle",
                                500, ItemStatus.AVAILABLE, LocalDateTime.now());

                int itemId = itemRepository.save(bicycle);

                LocalDateTime startTime = LocalDateTime.now();
                LocalDateTime dueDate = startTime.plusDays(3);

                Rental rental = new Rental(
                                0, itemId, renter.getId(),
                                startTime, dueDate, null, RentalStatus.ACTIVE);

                int rentalId = rentalRepository.save(rental);

                List<RentalDetails> details = rentalRepository.findAllActiveRentalDetailsByOwnerId(owner.getId());

                assertEquals(1, details.size());

                RentalDetails result = details.get(0);

                assertEquals(rentalId, result.getRentalId());
                assertEquals("Bicycle", result.getItemName());
                assertEquals("Peter", result.getRenterUsername());
                assertEquals(dueDate, result.getDueDate());
                assertEquals(RentalStatus.ACTIVE, result.getStatus());

                User anotherOwner = new User(0, "James", LocalDateTime.now());
                userRepository.save(anotherOwner);
                anotherOwner = userRepository.findByUsername("James");

                List<RentalDetails> otherDetails = rentalRepository.findAllActiveRentalDetailsByOwnerId(
                                anotherOwner.getId());

                assertTrue(otherDetails.isEmpty());
        }
}