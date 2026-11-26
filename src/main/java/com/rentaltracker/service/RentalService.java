package com.rentaltracker.service;

import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.repository.ItemRepository;

public class RentalService {

    private final RentalRepository rentalRepository;
    private final ItemRepository itemRepository;

    public RentalService(
            RentalRepository rentalRepository,
            ItemRepository itemRepository
    ) {
        this.rentalRepository = rentalRepository;
        this.itemRepository = itemRepository;
    }
}