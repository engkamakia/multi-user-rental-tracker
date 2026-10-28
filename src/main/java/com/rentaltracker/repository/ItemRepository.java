package com.rentaltracker.repository;

import com.rentaltracker.domain.Item;

import java.util.List;
import java.util.Optional;

public interface ItemRepository {

    List<Item> findByOwnerId(int ownerId);

    Optional<Item> findById(int itemId);

    Item save(Item item);

    void update(Item item);
}
