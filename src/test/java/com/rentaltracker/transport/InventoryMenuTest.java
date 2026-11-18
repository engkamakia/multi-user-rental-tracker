
package com.rentaltracker.transport;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.service.ItemService;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InventoryMenuTest {

    @Test
    void shouldDisplayMessageWhenInventoryIsEmpty() {
        FakeItemRepository itemRepository = new FakeItemRepository();

        InventoryMenu menu = createMenu(
                itemRepository,
                new FakeRentalRepository(),
                ""
        );

        assertDoesNotThrow(menu::showInventory);
    }

    @Test
    void shouldNavigateBetweenInventoryPages() {
        FakeItemRepository itemRepository = new FakeItemRepository();
        addItems(itemRepository, 6);

        InventoryMenu menu = createMenu(
                itemRepository,
                new FakeRentalRepository(),
                "P\nN\nN\nP\nB\n"
        );

        assertDoesNotThrow(menu::showInventory);
    }

    @Test
    void shouldHandleInvalidInventoryChoices() {
        FakeItemRepository itemRepository = new FakeItemRepository();
        addItems(itemRepository, 1);

        InventoryMenu menu = createMenu(
                itemRepository,
                new FakeRentalRepository(),
                "abc\n0\nB\n"
        );

        assertDoesNotThrow(menu::showInventory);
    }

    @Test
    void shouldOpenItemDetailsAndReturnToInventory() {
        FakeItemRepository itemRepository = new FakeItemRepository();
        addItems(itemRepository, 1);

        InventoryMenu menu = createMenu(
                itemRepository,
                new FakeRentalRepository(),
                "1\nB\nB\n"
        );

        assertDoesNotThrow(menu::showInventory);
    }

    @Test
    void shouldDelistAndRelistAnItem() {
        FakeItemRepository itemRepository = new FakeItemRepository();
        addItems(itemRepository, 1);

        InventoryMenu menu = createMenu(
                itemRepository,
                new FakeRentalRepository(),
                "1\nD\nR\nB\nB\n"
        );

        menu.showInventory();

        Item item = itemRepository.findById(1).orElseThrow();

        assertEquals(ItemStatus.AVAILABLE, item.getStatus());
    }

    @Test
    void shouldHandleFailedDelistingOperation() {
        FakeItemRepository itemRepository = new FakeItemRepository();
        addItems(itemRepository, 1);

        Item item = itemRepository.findById(1).orElseThrow();
        item.delist();

        InventoryMenu menu = createMenu(
                itemRepository,
                new FakeRentalRepository(),
                "1\nD\n\nB\nB\n"
        );

        assertDoesNotThrow(menu::showInventory);

        assertEquals(
                ItemStatus.UNLISTED,
                itemRepository.findById(1).orElseThrow().getStatus()
        );
    }

    @Test
    void shouldHandleFailedRelistingOperation() {
        FakeItemRepository itemRepository = new FakeItemRepository();
        addItems(itemRepository, 1);

        InventoryMenu menu = createMenu(
                itemRepository,
                new FakeRentalRepository(),
                "1\nR\n\nB\nB\n"
        );

        assertDoesNotThrow(menu::showInventory);

        assertEquals(
                ItemStatus.AVAILABLE,
                itemRepository.findById(1).orElseThrow().getStatus()
        );
    }

    @Test
    void shouldHandleInvalidItemDetailsChoice() {
        FakeItemRepository itemRepository = new FakeItemRepository();
        addItems(itemRepository, 1);

        InventoryMenu menu = createMenu(
                itemRepository,
                new FakeRentalRepository(),
                "1\nX\nB\nB\n"
        );

        assertDoesNotThrow(menu::showInventory);
    }

    @Test
    void shouldRejectItemNumberGreaterThanDisplayedItems() {
        FakeItemRepository itemRepository = new FakeItemRepository();
        addItems(itemRepository, 1);

        InventoryMenu menu = createMenu(
                itemRepository,
                new FakeRentalRepository(),
                "2\nB\n"
        );

        assertDoesNotThrow(menu::showInventory);
    }
    private InventoryMenu createMenu(
            FakeItemRepository itemRepository,
            FakeRentalRepository rentalRepository,
            String input
    ) {
        Scanner scanner = new Scanner(input);

        ItemService itemService = new ItemService(
                itemRepository,
                rentalRepository
        );

        return new InventoryMenu(scanner, itemService, 1);
    }

    private void addItems(FakeItemRepository repository, int count) {
        for (int i = 1; i <= count; i++) {
            repository.save(new Item(
                    i,
                    "Item " + i,
                    "Description for item " + i,
                    new BigDecimal("1000"),
                    1,
                    LocalDateTime.now()
            ));
        }
    }

    private static class FakeItemRepository implements ItemRepository {

        private final Map<Integer, Item> items = new LinkedHashMap<>();

        @Override
        public List<Item> findByOwnerId(int ownerId) {
            List<Item> result = new ArrayList<>();

            for (Item item : items.values()) {
                if (item.getOwnerId() == ownerId) {
                    result.add(item);
                }
            }

            return result;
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

        @Override
        public boolean hasActiveRental(int itemId) {
            return false;
        }
    }
}
