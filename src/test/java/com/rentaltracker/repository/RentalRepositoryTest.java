package com.rentaltracker.repository;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;

import com.rentaltracker.infrastructure.DatabaseConnection;

class RentalRepositoryTest {

    @TempDir
    Path tempDir;

    private DatabaseConnection databaseConnection;
    private RentalRepository rentalRepository;

    @BeforeEach
    void setUp() throws SQLException, IOException {

        String databasePath = tempDir.resolve("test.db").toString();

        databaseConnection =
                new DatabaseConnection("jdbc:sqlite:" + databasePath);

        databaseConnection.initializeDatabase();

        rentalRepository = new RentalRepository(databaseConnection);
    }
}