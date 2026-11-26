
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
import com.rentaltracker.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RentalServiceTest {

    @TempDir
    Path tempDir;

    private DatabaseConnection databaseConnection;
    private ItemRepository itemRepository;
    private RentalRepository rentalRepository;
    private UserRepository userRepository;
    private RentalService rentalService;

    private int ownerId;

    @BeforeEach
    void setUp() throws Exception {

        String databaseUrl = "jdbc:sqlite:"
                + tempDir.resolve("test.db").toAbsolutePath();

        databaseConnection = new DatabaseConnection(databaseUrl);
        databaseConnection.initializeDatabase();

        itemRepository = new ItemRepository(databaseConnection);
        rentalRepository = new RentalRepository(databaseConnection);
        userRepository = new UserRepository(databaseConnection);

        userRepository.save(new User(0, "owner", null));
        ownerId = userRepository.findByUsername("owner").getId();

        rentalService = new RentalService(
                databaseConnection,
                rentalRepository,
                itemRepository,
                userRepository
        );
    }

    private int createItem(String name, ItemStatus status) {

        Item item = new Item(
                0,
                ownerId,
                name,
                "Test description",
                500.0,
                status,
                LocalDateTime.now()
        );

        return itemRepository.save(item);
    }

    @Test
    void shouldRentAvailableItem() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        int rentalId = rentalService.rentItem(
                itemId, ownerId, "renter", 3);

        Rental rental = rentalRepository.findById(rentalId);
        Item item = itemRepository.findById(itemId);

        assertNotNull(rental);
        assertEquals(RentalStatus.ACTIVE, rental.getStatus());
        assertEquals(ItemStatus.RENTED, item.getStatus());
    }

    @Test
    void shouldCreateNewRenterWhenUsernameDoesNotExist() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        int rentalId = rentalService.rentItem(
                itemId, ownerId, "newrenter", 3);

        Rental rental = rentalRepository.findById(rentalId);
        User renter = userRepository.findByUsername("newrenter");

        assertNotNull(renter);
        assertEquals(renter.getId(), rental.getRenterId());
    }

    @Test
    void shouldReuseExistingRenter() throws Exception {

        userRepository.save(new User(0, "existingrenter", null));

        int renterId =
                userRepository.findByUsername("existingrenter").getId();

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        int rentalId = rentalService.rentItem(
                itemId, ownerId, "existingrenter", 3);

        Rental rental = rentalRepository.findById(rentalId);

        assertEquals(renterId, rental.getRenterId());
    }

    @Test
    void shouldCalculateRentalDueDate() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        int rentalId = rentalService.rentItem(
                itemId, ownerId, "renter", 3);

        Rental rental = rentalRepository.findById(rentalId);

        assertEquals(
                rental.getStartTime().plusDays(3),
                rental.getDueDate()
        );
    }

    @Test
    void shouldRejectMissingItem() {

        assertThrows(IllegalArgumentException.class,
                () -> rentalService.rentItem(
                        999, ownerId, "renter", 3));
    }

    @Test
    void shouldRejectAnotherOwnersItem() throws Exception {

        userRepository.save(new User(0, "anotherowner", null));

        int anotherOwnerId =
                userRepository.findByUsername("anotherowner").getId();

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        assertThrows(IllegalArgumentException.class,
                () -> rentalService.rentItem(
                        itemId, anotherOwnerId, "renter", 3));
    }

    @Test
    void shouldRejectUnavailableItem() {

        int itemId = createItem("Bicycle", ItemStatus.UNLISTED);

        assertThrows(IllegalArgumentException.class,
                () -> rentalService.rentItem(
                        itemId, ownerId, "renter", 3));
    }

    @Test
    void shouldRejectZeroOrNegativeRentalDays() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        assertThrows(IllegalArgumentException.class,
                () -> rentalService.rentItem(
                        itemId, ownerId, "renter", 0));

        assertThrows(IllegalArgumentException.class,
                () -> rentalService.rentItem(
                        itemId, ownerId, "renter", -2));
    }

    @Test
    void shouldReturnRentalAndMakeItemAvailable() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        int rentalId = rentalService.rentItem(
                itemId, ownerId, "renter", 3);

        rentalService.returnItem(rentalId);

        Rental rental = rentalRepository.findById(rentalId);
        Item item = itemRepository.findById(itemId);

        assertEquals(RentalStatus.CLOSED, rental.getStatus());
        assertNotNull(rental.getReturnedAt());
        assertEquals(ItemStatus.AVAILABLE, item.getStatus());
    }

    @Test
    void shouldKeepDelistedItemUnlistedAfterReturn() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        int rentalId = rentalService.rentItem(
                itemId, ownerId, "renter", 3);

        itemRepository.updateStatus(itemId, ItemStatus.UNLISTED);

        rentalService.returnItem(rentalId);

        Item item = itemRepository.findById(itemId);

        assertEquals(ItemStatus.UNLISTED, item.getStatus());
    }

    @Test
    void shouldRejectReturningMissingRental() {

        assertThrows(IllegalArgumentException.class,
                () -> rentalService.returnItem(999));
    }

    @Test
    void shouldRejectReturningAlreadyClosedRental() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        int rentalId = rentalService.rentItem(
                itemId, ownerId, "renter", 3);

        rentalService.returnItem(rentalId);

        assertThrows(IllegalArgumentException.class,
                () -> rentalService.returnItem(rentalId));
    }

    @Test
    void shouldGetActiveRentalsForOwner() throws Exception {

        int firstItemId = createItem("Bicycle", ItemStatus.AVAILABLE);
        int secondItemId = createItem("Drill", ItemStatus.AVAILABLE);

        rentalService.rentItem(
                firstItemId, ownerId, "renter1", 3);

        rentalService.rentItem(
                secondItemId, ownerId, "renter2", 5);

        List<RentalDetails> rentals =
                rentalService.getActiveRentals(ownerId);

        assertEquals(2, rentals.size());
    }
}
