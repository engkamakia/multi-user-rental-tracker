package com.rentaltracker.service;

import com.rentaltracker.repository.RentalRepository;
import com.rentaltracker.infrastructure.DatabaseConnection;
import com.rentaltracker.repository.ItemRepository;

public class RentalService {

    private final RentalRepository rentalRepository;
    private final ItemRepository itemRepository;
    private final DatabaseConnection databaseConnection;

    public RentalService(
            DatabaseConnection databaseConnection,
            RentalRepository rentalRepository,
            ItemRepository itemRepository) {
        this.databaseConnection = databaseConnection;
        this.rentalRepository = rentalRepository;
        this.itemRepository = itemRepository;
    }
}