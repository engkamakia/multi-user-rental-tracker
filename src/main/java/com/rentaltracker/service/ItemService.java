
package com.rentaltracker.service;

import java.time.LocalDateTime;
import java.util.List;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ItemService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ItemService.class);

    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public ItemService(
            ItemRepository itemRepository,
            RentalRepository rentalRepository,
            UserRepository userRepository) {

        this.itemRepository = itemRepository;
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
    }

    // View items belonging to the logged-in user.
    public List<Item> getOwnerInventory(int ownerId) {
        return itemRepository.findAllByOwnerId(ownerId);
    }

    // Browse available items belonging to other users.
    public List<Item> getAvailableListings(int userId) {
        return itemRepository.findAvailableItemsExcludingOwner(userId);
    }

    // Delist an item.
    public void delistItem(int itemId, int ownerId) {

        Item item = itemRepository.findById(itemId);

        if (item == null) {
            throw validationError(
                    "ITEM_VALIDATION_FAILED",
                    "Item does not exist.",
                    itemId,
                    ownerId
            );
        }

        if (item.getOwnerId() != ownerId) {
            throw validationError(
                    "ITEM_OWNERSHIP_VIOLATION",
                    "You cannot delist another owner's item.",
                    itemId,
                    ownerId
            );
        }

        if (item.getStatus() == ItemStatus.UNLISTED) {
            throw validationError(
                    "ITEM_VALIDATION_FAILED",
                    "This item is already unlisted.",
                    itemId,
                    ownerId
            );
        }

        itemRepository.updateStatus(itemId, ItemStatus.UNLISTED);

        LOGGER.atInfo()
                .addKeyValue("event", "ITEM_DELISTED")
                .addKeyValue("itemId", itemId)
                .addKeyValue("ownerId", ownerId)
                .log("Item delisted successfully.");
    }

    // Relist an item.
    public void relistItem(int itemId, int ownerId) {

        Item item = itemRepository.findById(itemId);

        if (item == null) {
            throw validationError(
                    "ITEM_VALIDATION_FAILED",
                    "Item does not exist.",
                    itemId,
                    ownerId
            );
        }

        if (item.getOwnerId() != ownerId) {
            throw validationError(
                    "ITEM_OWNERSHIP_VIOLATION",
                    "You cannot relist another owner's item.",
                    itemId,
                    ownerId
            );
        }

        if (item.getStatus() != ItemStatus.UNLISTED) {
            throw validationError(
                    "ITEM_VALIDATION_FAILED",
                    "Only unlisted items can be relisted.",
                    itemId,
                    ownerId
            );
        }

        if (rentalRepository.findActiveByItemId(itemId) != null) {
            throw validationError(
                    "ITEM_VALIDATION_FAILED",
                    "This item must be returned before it can be relisted.",
                    itemId,
                    ownerId
            );
        }

        itemRepository.updateStatus(itemId, ItemStatus.AVAILABLE);

        LOGGER.atInfo()
                .addKeyValue("event", "ITEM_RELISTED")
                .addKeyValue("itemId", itemId)
                .addKeyValue("ownerId", ownerId)
                .log("Item relisted successfully.");
    }

    // Create a new item.
    public int createItem(
            int ownerId,
            String name,
            String description,
            double costPerDay) {

        if (userRepository.findById(ownerId) == null) {
            throw validationError(
                    "ITEM_VALIDATION_FAILED",
                    "User does not exist.",
                    null,
                    ownerId
            );
        }

        if (name == null || name.isBlank()) {
            throw validationError(
                    "ITEM_VALIDATION_FAILED",
                    "Item name is required.",
                    null,
                    ownerId
            );
        }

        if (!Double.isFinite(costPerDay) || costPerDay <= 0) {
            throw validationError(
                    "ITEM_VALIDATION_FAILED",
                    "Cost per day must be greater than zero.",
                    null,
                    ownerId
            );
        }

        Item item = new Item(
                0,
                ownerId,
                name,
                description,
                costPerDay,
                ItemStatus.AVAILABLE,
                LocalDateTime.now()
        );

        int itemId = itemRepository.save(item);

        LOGGER.atInfo()
                .addKeyValue("event", "ITEM_LISTED")
                .addKeyValue("itemId", itemId)
                .addKeyValue("ownerId", ownerId)
                .log("Item listed successfully.");

        return itemId;
    }

    // View available items belonging to the logged-in user.
    public List<Item> getAvailableItems(int ownerId) {
        List<Item> items = itemRepository.findAllByOwnerId(ownerId);

        return items.stream()
                .filter(item -> item.getStatus() == ItemStatus.AVAILABLE)
                .toList();
    }

    // Record rejected item operations.
    private IllegalArgumentException validationError(
            String event,
            String message,
            Integer itemId,
            int ownerId) {

        LOGGER.atWarn()
                .addKeyValue("event", event)
                .addKeyValue("itemId", itemId)
                .addKeyValue("ownerId", ownerId)
                .addKeyValue("reason", message)
                .log("Item operation rejected.");

        return new IllegalArgumentException(message);
    }
}
