
package com.rentaltracker.service;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ItemServiceActiveRentalTest {

    private FakeItemRepository itemRepository;
    private FakeRentalRepository rentalRepository;
    private ItemService itemService;

    @BeforeEach
    void setUp() {
        itemRepository = new FakeItemRepository();
        rentalRepository = new FakeRentalRepository();

        itemService = new ItemService(
                itemRepository,
                rentalRepository
        );

        Item item = new Item(
                1,
                "Canon Camera",
                "Digital camera for photography",
                new BigDecimal("1500"),
                1,
                LocalDateTime.now()
        );

        item.delist();
        itemRepository.save(item);

        rentalRepository.activeRental = true;
    }

    @Test
    void shouldPreventRelistingItemWithActiveRental() {
        assertThrows(
                IllegalStateException.class,
                () -> itemService.relistItem(1, 1)
        );

        Item item = itemRepository.findById(1).orElseThrow();

        assertEquals(ItemStatus.UNLISTED, item.getStatus());
    }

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

    private static class FakeRentalRepository implements RentalRepository {

        private boolean activeRental;

        @Override
        public boolean hasActiveRental(int itemId) {
            return activeRental;
        }
    }
}
