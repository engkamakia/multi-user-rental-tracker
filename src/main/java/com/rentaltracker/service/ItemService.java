
package com.rentaltracker.service;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import com.rentaltracker.repository.ItemRepository;
import com.rentaltracker.repository.RentalRepository;

import java.util.List;

public class ItemService {

    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;

    public ItemService(
            ItemRepository itemRepository,
            RentalRepository rentalRepository
    ) {
        this.itemRepository = itemRepository;
        this.rentalRepository = rentalRepository;
    }

    // Retrieve all items belonging to an owner
    public List<Item> getInventory(int ownerId) {
        return itemRepository.findByOwnerId(ownerId);
    }

    // Retrieve details of a particular item
    public Item getItemDetails(int itemId, int ownerId) {
        Item item = findOwnedItem(itemId, ownerId);
        return item;
    }

    // Delist an item
    public void delistItem(int itemId, int ownerId) {
        Item item = findOwnedItem(itemId, ownerId);

        if (item.getStatus() == ItemStatus.UNLISTED) {
            throw new IllegalStateException("Item is already unlisted");
        }

        item.delist();
        itemRepository.update(item);
    }

    // Relist an item
    public void relistItem(int itemId, int ownerId) {
        Item item = findOwnedItem(itemId, ownerId);

        if (item.getStatus() != ItemStatus.UNLISTED) {
            throw new IllegalStateException(
                    "Only unlisted items can be relisted"
            );
        }

        if (rentalRepository.hasActiveRental(itemId)) {
            throw new IllegalStateException(
                    "Cannot relist an item that is still rented"
            );
        }

        item.relist();
        itemRepository.update(item);
    }

    // Find an item and verify ownership
    private Item findOwnedItem(int itemId, int ownerId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Item not found")
                );

        if (item.getOwnerId() != ownerId) {
            throw new IllegalStateException(
                    "You are not authorized to access this item"
            );
        }

        return item;
    }
}
