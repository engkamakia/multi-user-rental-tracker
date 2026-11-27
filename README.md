# Rental Tracker

A Java command-line application that helps an individual manage personal items available for rent. The application allows an owner to list items, manage inventory, record rentals, and confirm returns. All information is stored in an SQLite database and remains available between application runs.

## Project Objective

The objective of this project is to build a database-driven application that demonstrates Java programming, object-oriented design, database integration, software testing, and collaborative development using Git.

## Features

- List items with a name, description, and daily rental cost.
- View personal inventory with pagination.
- View individual item details.
- Delist and relist items.
- Record rentals and renter information.
- Reuse existing renter records or create new ones.
- View active rentals and their due dates.
- Confirm item returns.
- Maintain rental history.
- Store application data in an SQLite database.

## Application Menu

```text
=== Rental tracker ===
1) List an item
2) View my inventory
3) Record a rental
4) Confirm a return
5) Exit
>
```

## Item Statuses

Items can have the following statuses:

- **AVAILABLE** – The item is available for rent.
- **RENTED** – The item is currently rented.
- **UNLISTED** – The item is not available for rent.

## Technologies Used

- Java 21
- Maven
- SQLite
- SQLite JDBC
- JUnit 5
- JaCoCo

## Project Structure

The application follows a layered architecture:

- **Domain:** Contains the main application models, including users, items, and rentals.
- **Repository:** Handles database operations and SQL queries.
- **Service:** Contains business logic and rental management rules.
- **Transport:** Handles the command-line interface and user interaction.
- **Infrastructure:** Handles database connections and initialization.

## Requirements

Install the following before running the application:

- JDK 21 or later
- Apache Maven
- Git

## Running the Application

Clone the repository and navigate to the project directory.

Compile the application:

```bash
mvn compile
```

Run the application:

```bash
mvn exec:java -Dexec.mainClass="com.rentaltracker.Main"
```

The application initializes the SQLite database when it is first run.

## Running Tests

Run all tests:

```bash
mvn clean test
```

Run the full Maven verification:

```bash
mvn clean verify
```

## Test Coverage

The project uses JaCoCo to generate test coverage reports.

After running `mvn clean verify`, open:

```text
target/site/jacoco/index.html
```

## Database

The application uses SQLite and stores its data in `rental_tracker.db`.

The database contains three main tables:

- **users** – Stores owner and renter information.
- **listed_items** – Stores listed items, their owners, rental costs, and statuses.
- **rentals** – Stores rental transactions, due dates, and return information.

See [ER-Diagram.md](ER-Diagram.md) for the database structure, columns, constraints, and relationships.

## Project Team

| Role | Name |
|---|---|
| Team Leader | Andrew Irungu |
| Member | Esther Muthusi |
| Member | George Macharia |

## Project Repository

[Rental Tracker – Kood Repository](https://gitea.kood.tech/andrewirungu/rental-tracker)