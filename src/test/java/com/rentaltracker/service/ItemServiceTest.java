
package com.rentaltracker.service;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ItemServiceTest {

    private FakeItemRepository itemRepository;
    private FakeRentalRepository rentalRepository;
    private ItemService itemService;

    @BeforeEach
    void setUp() {
        itemRepository = new FakeItemRepository();
        rentalRepository = new FakeRentalRepository();

        itemService = new ItemService(itemRepository, rentalRepository);

        itemRepository.save(createItem(1, "Camera", 1));
        itemRepository.save(createItem(2, "Laptop", 1));
        itemRepository.save(createItem(3, "Projector", 2));
    }

    private Item createItem(int id, String name, int ownerId) {
        return new Item(
                id,
                name,
                "Test description",
                new BigDecimal("100.00"),
                ownerId,
                LocalDateTime.of(2026, 11, 17, 10, 0)
        );
    }

    @Test
    void shouldReturnInventoryForOwner() {
        List<Item> inventory = itemService.getInventory(1);

        assertEquals(2, inventory.size());
    }

    @Test
    void shouldReturnItemDetailsForOwner() {
        Item item = itemService.getItemDetails(1, 1);

        assertEquals("Camera", item.getName());
    }

    @Test
    void shouldRejectAccessToNonexistentItem() {
        assertThrows(
                IllegalArgumentException.class,
                () -> itemService.getItemDetails(99, 1)
        );
    }

    @Test
    void shouldRejectAccessToAnotherOwnersItem() {
        assertThrows(
                IllegalStateException.class,
                () -> itemService.getItemDetails(3, 1)
        );
    }

    @Test
    void shouldDelistAvailableItem() {
        itemService.delistItem(1, 1);

        assertEquals(
                ItemStatus.UNLISTED,
                itemRepository.findById(1).orElseThrow().getStatus()
        );
    }

    @Test
    void shouldRejectDelistingAlreadyUnlistedItem() {
        itemService.delistItem(1, 1);

        assertThrows(
                IllegalStateException.class,
                () -> itemService.delistItem(1, 1)
        );
    }

    @Test
    void shouldRelistUnlistedItemWithoutActiveRental() {
        itemService.delistItem(1, 1);
        itemService.relistItem(1, 1);

        assertEquals(
                ItemStatus.AVAILABLE,
                itemRepository.findById(1).orElseThrow().getStatus()
        );
    }

    @Test
    void shouldRejectRelistingItemThatIsNotUnlisted() {
        assertThrows(
                IllegalStateException.class,
                () -> itemService.relistItem(1, 1)
        );
    }

    @Test
    void shouldRejectRelistingItemWithActiveRental() {
        itemService.delistItem(1, 1);
        rentalRepository.addActiveRental(1);

        assertThrows(
                IllegalStateException.class,
                () -> itemService.relistItem(1, 1)
        );
    }

    @Test
    void shouldRejectDelistingAnotherOwnersItem() {
        assertThrows(
                IllegalStateException.class,
                () -> itemService.delistItem(3, 1)
        );
    }

    // In-memory test implementation of ItemRepository
    private static class FakeItemRepository implements ItemRepository {

        private final Map<Integer, Item> items = new HashMap<>();

        @Override
        public List<Item> findByOwnerId(int ownerId) {
            return items.values().stream()
                    .filter(item -> item.getOwnerId() == ownerId)
                    .toList();
        }

        @Override
        public Optional<Item> findById(int itemId) {
            return Optional.ofNullable(items.get(itemId));
        }

        @Override
        public Item save(Item item) {
            items.put(item.getId(), item);
            return item;
        }

        @Override
        public void update(Item item) {
            items.put(item.getId(), item);
        }
    }

    // In-memory test implementation of RentalRepository
    private static class FakeRentalRepository implements RentalRepository {

        private final Set<Integer> activeRentals = new HashSet<>();

        @Override
        public boolean hasActiveRental(int itemId) {
            return activeRentals.contains(itemId);
        }

        void addActiveRental(int itemId) {
            activeRentals.add(itemId);
        }
    }
}
