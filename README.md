# Rental Tracker

A Java command-line application for tracking personal items available for rent. It allows an owner to list items, manage inventory, record rentals, and confirm returns. Data is stored in an SQLite database.

## Features

- List items with a name, description, and daily rental cost.
- View inventory with pagination.
- View item details.
- Delist and relist items.
- Record rentals and renter information.
- Confirm item returns.
- Retain rental history.
- Store data between application runs.

## Technologies

- Java 21
- Maven
- SQLite
- SQLite JDBC
- JUnit 5
- JaCoCo

## Requirements

Install the following:

- JDK 21 or later
- Maven
- Git

## Running the application

Clone the repository and navigate to the project directory.

Compile and run the application:

```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.rentaltracker.Main"
```

The application creates and initializes the SQLite database when needed.

## Running tests

Run all tests:

```bash
mvn clean test
```

Run the full Maven verification and generate the JaCoCo coverage report:

```bash
mvn clean verify
```

Open the coverage report at:

```text
target/site/jacoco/index.html
```

## Database

The application uses SQLite and stores its data in `rental_tracker.db`.

The database contains three tables:

- `users` – stores the owner and renter information.
- `listed_items` – stores items available for rental and their statuses.
- `rentals` – stores rental transactions, due dates, and return information.

See [ER-Diagram.md](ER-Diagram.md) for the database relationships and structure.