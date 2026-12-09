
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

        // Create the item owner.
        userRepository.save(new User(0, "owner", null));
        ownerId = userRepository.findByUsername("owner").getId();

        // Create the user who will rent items.
        userRepository.save(new User(0, "renter", null));
        renterId = userRepository.findByUsername("renter").getId();

        rentalService = new RentalService(
                databaseConnection,
                rentalRepository,
                itemRepository,
                userRepository
        );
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
                LocalDateTime.now()
        );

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
                rental.getDueDate()
        );
    }

    @Test
    void shouldRejectMissingItem() {

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.rentItem(999, renterId, 3)
        );
    }

    @Test
    void shouldRejectRentingOwnItem() {

        // The renter also owns this item.
        int itemId = createItemForOwner(
                renterId,
                "My Bicycle",
                ItemStatus.AVAILABLE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.rentItem(itemId, renterId, 3)
        );
    }

    @Test
    void shouldRejectUnavailableItem() {

        int itemId = createItem("Bicycle", ItemStatus.UNLISTED);

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.rentItem(itemId, renterId, 3)
        );
    }

    @Test
    void shouldRejectZeroOrNegativeRentalDays() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.rentItem(itemId, renterId, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.rentItem(itemId, renterId, -2)
        );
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
                () -> rentalService.returnItem(999, ownerId)
        );
    }

    @Test
    void shouldRejectReturningAlreadyClosedRental() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        int rentalId = rentalService.rentItem(itemId, renterId, 3);

        rentalService.returnItem(rentalId, ownerId);

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.returnItem(rentalId, ownerId)
        );
    }

    @Test
    void shouldRejectAnotherOwnerConfirmingReturn() throws Exception {

        int itemId = createItem("Bicycle", ItemStatus.AVAILABLE);

        int rentalId = rentalService.rentItem(itemId, renterId, 3);

        // Create another user who does not own the item.
        userRepository.save(new User(0, "anotherOwner", null));

        int anotherOwnerId =
                userRepository.findByUsername("anotherOwner").getId();

        assertThrows(
                IllegalArgumentException.class,
                () -> rentalService.returnItem(rentalId, anotherOwnerId)
        );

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

        List<RentalDetails> rentals =
                rentalService.getActiveRentals(ownerId);

        assertEquals(2, rentals.size());
    }
}
