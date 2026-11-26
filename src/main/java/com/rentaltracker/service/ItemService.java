package com.rentaltracker.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import com.rentaltracker.repository.ItemRepository;

import com.rentaltracker.domain.Item;
import com.rentaltracker.domain.ItemStatus;
import java.sql.SQLException;
import java.util.List;

import com.rentaltracker.repository.RentalRepository;

public class ItemService {

    private final ItemRepository itemRepository;
    private final RentalRepository rentalRepository;

    public ItemService(ItemRepository itemRepository, RentalRepository rentalRepository) {
        this.itemRepository = itemRepository;
        this.rentalRepository = rentalRepository;
    }

    public List<Item> getOwnerInventory(int ownerId) throws SQLException {
        return itemRepository.findAllByOwnerId(ownerId);
    }

    public void delistItem(int itemId, int ownerId) throws SQLException {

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

    public void relistItem(int itemId, int ownerId) throws SQLException {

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

    public int createItem(
            int ownerId,
            String name,
            String description,
            double costPerDay) {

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

    public List<Item> getAvailableItems(int ownerId) throws SQLException {
    List<Item> items = itemRepository.findAllByOwnerId(ownerId);

    return items.stream()
            .filter(item -> item.getStatus() == ItemStatus.AVAILABLE)
            .toList();
}
}