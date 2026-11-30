package com.rentaltracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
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
import com.rentaltracker.exception.DataMappingException;
import com.rentaltracker.exception.RecordNotFoundException;
import com.rentaltracker.infrastructure.DatabaseConnection;

import java.sql.Statement;
import com.rentaltracker.exception.DatabaseOperationException;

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
        void shouldThrowDataMappingExceptionWhenStartTimeIsInvalid() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);
                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                User owner = new User(0, "owner", LocalDateTime.now());
                userRepository.save(owner);

                User renter = new User(0, "renter", LocalDateTime.now());
                userRepository.save(renter);

                User savedOwner = userRepository.findByUsername("owner");
                User savedRenter = userRepository.findByUsername("renter");

                Item item = new Item(
                                0,
                                savedOwner.getId(),
                                "Laptop",
                                "Test laptop",
                                1000.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                String sql = """
                                INSERT INTO rentals
                                (item_id, renter_id, start_time, due_date, status)
                                VALUES (?, ?, ?, ?, ?)
                                """;

                try (Connection connection = databaseConnection.connect();
                                PreparedStatement statement = connection.prepareStatement(sql)) {

                        statement.setInt(1, itemId);
                        statement.setInt(2, savedRenter.getId());
                        statement.setString(3, "invalid-date");
                        statement.setString(4, LocalDateTime.now().plusDays(5).toString());
                        statement.setString(5, "ACTIVE");

                        statement.executeUpdate();
                }

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findById(1));
        }

        @Test
        void shouldThrowDataMappingExceptionWhenDueDateIsInvalid() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);
                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                User owner = new User(0, "owner", LocalDateTime.now());
                userRepository.save(owner);

                User renter = new User(0, "renter", LocalDateTime.now());
                userRepository.save(renter);

                User savedOwner = userRepository.findByUsername("owner");
                User savedRenter = userRepository.findByUsername("renter");

                Item item = new Item(
                                0,
                                savedOwner.getId(),
                                "Laptop",
                                "Test laptop",
                                1000.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                String sql = """
                                INSERT INTO rentals
                                (item_id, renter_id, start_time, due_date, status)
                                VALUES (?, ?, ?, ?, ?)
                                """;

                try (Connection connection = databaseConnection.connect();
                                PreparedStatement statement = connection.prepareStatement(sql)) {

                        statement.setInt(1, itemId);
                        statement.setInt(2, savedRenter.getId());
                        statement.setString(3, LocalDateTime.now().toString());
                        statement.setString(4, "invalid-date");
                        statement.setString(5, "ACTIVE");

                        statement.executeUpdate();
                }

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findById(1));
        }

        @Test
        void shouldThrowDataMappingExceptionWhenReturnedAtIsInvalid() throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);
                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                User owner = new User(0, "owner", LocalDateTime.now());
                userRepository.save(owner);

                User renter = new User(0, "renter", LocalDateTime.now());
                userRepository.save(renter);

                User savedOwner = userRepository.findByUsername("owner");
                User savedRenter = userRepository.findByUsername("renter");

                Item item = new Item(
                                0,
                                savedOwner.getId(),
                                "Laptop",
                                "Test laptop",
                                1000.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                String sql = """
                                INSERT INTO rentals
                                (item_id, renter_id, start_time, due_date, returned_at, status)
                                VALUES (?, ?, ?, ?, ?, ?)
                                """;

                try (Connection connection = databaseConnection.connect();
                                PreparedStatement statement = connection.prepareStatement(sql)) {

                        statement.setInt(1, itemId);
                        statement.setInt(2, savedRenter.getId());
                        statement.setString(3, LocalDateTime.now().toString());
                        statement.setString(4, LocalDateTime.now().plusDays(5).toString());
                        statement.setString(5, "invalid-date");
                        statement.setString(6, "CLOSED");

                        statement.executeUpdate();
                }

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findById(1));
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

                assertThrows(RecordNotFoundException.class, () -> {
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
                assertEquals(startTime, result.getStartTime());
                assertEquals(RentalStatus.ACTIVE, result.getStatus());

                User anotherOwner = new User(0, "James", LocalDateTime.now());
                userRepository.save(anotherOwner);
                anotherOwner = userRepository.findByUsername("James");

                List<RentalDetails> otherDetails = rentalRepository.findAllActiveRentalDetailsByOwnerId(
                                anotherOwner.getId());

                assertTrue(otherDetails.isEmpty());
        }

        // Tests for invalid dates in findActiveByItemId()

        @Test
        void shouldThrowDataMappingExceptionWhenActiveRentalStartTimeIsInvalid()
                        throws SQLException {

                int[] ids = insertRentalWithDates(
                                "invalid-date",
                                LocalDateTime.now().plusDays(5).toString(),
                                null);

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findActiveByItemId(ids[1]));
        }

        @Test
        void shouldThrowDataMappingExceptionWhenActiveRentalDueDateIsInvalid()
                        throws SQLException {

                int[] ids = insertRentalWithDates(
                                LocalDateTime.now().toString(),
                                "invalid-date",
                                null);

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findActiveByItemId(ids[1]));
        }

        @Test
        void shouldThrowDataMappingExceptionWhenActiveRentalReturnedAtIsInvalid()
                        throws SQLException {

                int[] ids = insertRentalWithDates(
                                LocalDateTime.now().toString(),
                                LocalDateTime.now().plusDays(5).toString(),
                                "invalid-date");

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findActiveByItemId(ids[1]));
        }

        // Tests for invalid dates in findAllActiveByOwnerId()

        @Test
        void shouldThrowDataMappingExceptionWhenOwnerRentalStartTimeIsInvalid()
                        throws SQLException {

                int[] ids = insertRentalWithDates(
                                "invalid-date",
                                LocalDateTime.now().plusDays(5).toString(),
                                null);

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findAllActiveByOwnerId(ids[0]));
        }

        @Test
        void shouldThrowDataMappingExceptionWhenOwnerRentalDueDateIsInvalid()
                        throws SQLException {

                int[] ids = insertRentalWithDates(
                                LocalDateTime.now().toString(),
                                "invalid-date",
                                null);

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findAllActiveByOwnerId(ids[0]));
        }

        @Test
        void shouldThrowDataMappingExceptionWhenOwnerRentalReturnedAtIsInvalid()
                        throws SQLException {

                int[] ids = insertRentalWithDates(
                                LocalDateTime.now().toString(),
                                LocalDateTime.now().plusDays(5).toString(),
                                "invalid-date");

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findAllActiveByOwnerId(ids[0]));
        }

        // Test for invalid due date in findAllActiveRentalDetailsByOwnerId()

        @Test
        void shouldThrowDataMappingExceptionWhenRentalDetailsDueDateIsInvalid()
                        throws SQLException {

                int[] ids = insertRentalWithDates(
                                LocalDateTime.now().toString(),
                                "invalid-date",
                                null);

                assertThrows(
                                DataMappingException.class,
                                () -> rentalRepository.findAllActiveRentalDetailsByOwnerId(ids[0]));
        }

        // Helper method used by the seven tests above

        private int[] insertRentalWithDates(
                        String startTime,
                        String dueDate,
                        String returnedAt) throws SQLException {

                UserRepository userRepository = new UserRepository(databaseConnection);

                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                userRepository.save(new User(0, "MappingOwner", null));
                userRepository.save(new User(0, "MappingRenter", null));

                User owner = userRepository.findByUsername("MappingOwner");
                User renter = userRepository.findByUsername("MappingRenter");

                Item item = new Item(
                                0,
                                owner.getId(),
                                "Test item",
                                "Test description",
                                500.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                String sql = """
                                INSERT INTO rentals
                                (item_id, renter_id, start_time, due_date, returned_at, status)
                                VALUES (?, ?, ?, ?, ?, 'ACTIVE')
                                """;

                try (Connection connection = databaseConnection.connect();
                                PreparedStatement statement = connection.prepareStatement(sql)) {

                        statement.setInt(1, itemId);
                        statement.setInt(2, renter.getId());
                        statement.setString(3, startTime);
                        statement.setString(4, dueDate);
                        statement.setString(5, returnedAt);

                        statement.executeUpdate();
                }

                return new int[] { owner.getId(), itemId };
        }

        @Test
        void shouldRejectInvalidRentalStatus() throws SQLException {

                int[] ids = insertRentalWithDates(
                                LocalDateTime.now().toString(),
                                LocalDateTime.now().plusDays(5).toString(),
                                null);

                String sql = """
                                INSERT INTO rentals
                                (item_id, renter_id, start_time, due_date, status)
                                VALUES (?, ?, ?, ?, ?)
                                """;

                try (Connection connection = databaseConnection.connect();
                                PreparedStatement statement = connection.prepareStatement(sql)) {

                        statement.setInt(1, ids[1]);
                        statement.setInt(2, 2);
                        statement.setString(3, LocalDateTime.now().toString());
                        statement.setString(4, LocalDateTime.now().plusDays(3).toString());
                        statement.setString(5, "BROKEN");

                        assertThrows(SQLException.class, statement::executeUpdate);
                }
        }

        @Test
        void shouldRejectRentalWithNonExistentItemOrRenter() throws SQLException {
                UserRepository userRepository = new UserRepository(databaseConnection);
                ItemRepository itemRepository = new ItemRepository(databaseConnection);

                userRepository.save(new User(0, "owner", null));
                userRepository.save(new User(0, "renter", null));

                User owner = userRepository.findByUsername("owner");
                User renter = userRepository.findByUsername("renter");

                Item item = new Item(
                                0,
                                owner.getId(),
                                "Bicycle",
                                "Mountain bike",
                                500.0,
                                ItemStatus.AVAILABLE,
                                LocalDateTime.now());

                int itemId = itemRepository.save(item);

                String sql = """
                                INSERT INTO rentals
                                (item_id, renter_id, start_time, due_date, status)
                                VALUES (?, ?, ?, ?, ?)
                                """;

                // Try to use an item that does not exist.
                try (Connection connection = databaseConnection.connect();
                                PreparedStatement statement = connection.prepareStatement(sql)) {

                        statement.setInt(1, 999);
                        statement.setInt(2, renter.getId());
                        statement.setString(3, LocalDateTime.now().toString());
                        statement.setString(4, LocalDateTime.now().plusDays(3).toString());
                        statement.setString(5, "ACTIVE");

                        assertThrows(SQLException.class, statement::executeUpdate);
                }

                // Try to use a renter that does not exist.
                try (Connection connection = databaseConnection.connect();
                                PreparedStatement statement = connection.prepareStatement(sql)) {

                        statement.setInt(1, itemId);
                        statement.setInt(2, 999);
                        statement.setString(3, LocalDateTime.now().toString());
                        statement.setString(4, LocalDateTime.now().plusDays(3).toString());
                        statement.setString(5, "ACTIVE");

                        assertThrows(SQLException.class, statement::executeUpdate);
                }
        }

        @Test
        void shouldConvertDatabaseFailureIntoDatabaseOperationException() throws SQLException {

                try (Connection connection = databaseConnection.connect();
                                Statement statement = connection.createStatement()) {

                        statement.execute("DROP TABLE rentals");
                }

                assertThrows(
                                DatabaseOperationException.class,
                                () -> rentalRepository.findById(1));
        }

}