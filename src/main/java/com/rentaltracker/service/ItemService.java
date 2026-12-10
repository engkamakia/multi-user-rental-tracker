
package com.rentaltracker.service;

import java.time.LocalDateTime;
import java.util.List;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.UserRepository;

public class ItemService {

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
            throw new IllegalArgumentException("Item does not exist.");
        }

        if (item.getOwnerId() != ownerId) {
            throw new IllegalArgumentException(
                    "You cannot delist another owner's item.");
        }

        if (item.getStatus() == ItemStatus.UNLISTED) {
            throw new IllegalArgumentException(
                    "This item is already unlisted.");
        }

        itemRepository.updateStatus(itemId, ItemStatus.UNLISTED);
    }

    // Relist an item.
    public void relistItem(int itemId, int ownerId) {

        Item item = itemRepository.findById(itemId);

        if (item == null) {
            throw new IllegalArgumentException("Item does not exist.");
        }

        if (item.getOwnerId() != ownerId) {
            throw new IllegalArgumentException(
                    "You cannot relist another owner's item.");
        }

        if (item.getStatus() != ItemStatus.UNLISTED) {
            throw new IllegalArgumentException(
                    "Only unlisted items can be relisted.");
        }

        if (rentalRepository.findActiveByItemId(itemId) != null) {
            throw new IllegalArgumentException(
                    "This item must be returned before it can be relisted.");
        }

        itemRepository.updateStatus(itemId, ItemStatus.AVAILABLE);
    }

    // Create a new item.
    public int createItem(
            int ownerId,
            String name,
            String description,
            double costPerDay) {

        if (userRepository.findById(ownerId) == null) {
            throw new IllegalArgumentException("User does not exist.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }

        if (costPerDay <= 0) {
            throw new IllegalArgumentException(
                    "Cost per day must be greater than zero.");
        }

        Item item = new Item(
                0,
                ownerId,
                name,
                description,
                costPerDay,
                ItemStatus.AVAILABLE,
                LocalDateTime.now());

        return itemRepository.save(item);
    }

    // View available items belonging to the logged-in user.
    public List<Item> getAvailableItems(int ownerId) {
        List<Item> items = itemRepository.findAllByOwnerId(ownerId);

        return items.stream()
                .filter(item -> item.getStatus() == ItemStatus.AVAILABLE)
                .toList();
    }
}
