package com.rentaltracker.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ItemTest {

    @Test
    void newItemShouldHaveAvailableStatus() {
        Item item = new Item(
                1,
                "Ladder",
                "6-step aluminium ladder",
                new BigDecimal("5.00"),
                1,
                LocalDateTime.now()
        );

        assertEquals(ItemStatus.AVAILABLE, item.getStatus());
    }
   
    @Test
    void delistingAvailableItemShouldChangeStatusToUnlisted() {
        Item item = new Item(
                2,
                "Drill",
                "Electric hand drill",
                new BigDecimal("10.00"),
                1,
                LocalDateTime.now()
        );

        item.delist();

        assertEquals(ItemStatus.UNLISTED, item.getStatus());
    }

    
    @Test
    void delistingAlreadyUnlistedItemShouldThrowException() {
        Item item = new Item(
                3,
                "Ladder",
                "6-step aluminium ladder",
                new BigDecimal("5.00"),
                1,
                LocalDateTime.now()
        );

        item.delist();

        assertThrows(
                IllegalStateException.class,
                item::delist
        );
    }

    
    @Test
    void relistingUnlistedItemShouldChangeStatusToAvailable() {
        Item item = new Item(
                4,
                "Camera",
                "Digital camera",
                new BigDecimal("20.00"),
                1,
                LocalDateTime.now()
        );

        item.delist();
        item.relist();

        assertEquals(ItemStatus.AVAILABLE, item.getStatus());
    }

}