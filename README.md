# Multi-User Rental Tracker

A Java 21 command-line application that allows multiple users to list, browse, rent, and manage items through a shared SQLite database.

Users can create accounts, log in securely, list their own items, browse items listed by other users, rent available items, and confirm returns. The application enforces ownership rules, validates input, and maintains rental records across application restarts.

## Project Objective

The objective of this project is to develop a database-driven, multi-user rental management application that demonstrates object-oriented programming, layered architecture, database integration, secure authentication, software testing, logging, containerisation, and collaborative development using Git.

## Features

### User Authentication

- Register new user accounts.
- Securely hash passwords using Argon2.
- Log in using registered credentials.
- Reject duplicate usernames and invalid login credentials.
- Associate listings and rental transactions with authenticated users.

### Item Management

- List items with a name, description, and daily rental cost.
- Automatically assign the logged-in user as the item owner.
- View personal inventory with pagination.
- Browse available items listed by other users.
- Prevent users from renting their own items.
- Track item availability through status updates.

### Rental Management

- Rent available items listed by other users.
- Automatically assign the logged-in user as the renter.
- Record rental duration and due dates.
- Allow item owners to confirm returns.
- Enforce ownership rules when confirming returns.
- Update item availability after a confirmed return.
- Maintain rental transaction records.

### Validation and Error Handling

- Centralised validators for users, items, and rentals.
- Validate input at the service layer before database operations.
- Reject invalid usernames, passwords, item details, and rental durations.
- Handle database errors and invalid user actions.

### Logging

- Structured JSON application logs.
- Log application lifecycle events, database operations, authentication, and important rental activities.
- Use appropriate logging levels.
- Avoid exposing passwords and password hashes in logs.

## Application Menu

After successful login, users access the following menu:

```text
=== Rental tracker ===
1) List an item
2) View my inventory
3) Browse listings
4) Confirm a return
5) Exit
>
```

The application also provides registration and login options when starting.

## Item Statuses

Items can have the following statuses:

- **AVAILABLE** – The item is available for rent.
- **RENTED** – The item is currently rented.
- **UNLISTED** – The item is not available for browsing or renting.

## Technologies Used

- Java 21
- Apache Maven
- SQLite
- SQLite JDBC
- JUnit 5
- JaCoCo
- Password4j (Argon2 password hashing)
- SLF4J
- Logback
- Docker
- Docker Compose
- Git

## Project Architecture

The application follows a layered architecture:

- **Domain:** Contains application models, including users, items, rentals, and their statuses.
- **Validation:** Contains centralised validation rules for users, items, and rentals.
- **Repository:** Handles database operations and SQL queries.
- **Service:** Implements business logic, authentication, item management, rental operations, and ownership rules.
- **Transport:** Handles the command-line interface and user interaction.
- **Infrastructure:** Manages database connections and schema initialisation.
- **Security:** Handles password hashing and verification.

## Requirements

To run the application locally, install:

- JDK 21 or later
- Apache Maven
- Git

To run the application using Docker, install:

- Docker Desktop or Docker Engine
- Docker Compose

## Running the Application Locally

Clone the repository:

```bash
git clone https://gitea.kood.tech/georgemacharia/multi-user-rental-tracker.git
```

Navigate into the project directory:

```bash
cd multi-user-rental-tracker
```

Compile the application:

```bash
mvn compile
```

Run the application:

```bash
mvn exec:java -Dexec.mainClass="com.rentaltracker.Main"
```

The application initialises the SQLite database and schema when it starts for the first time.

The database is stored in:

```text
rental_tracker.db
```

## Running with Docker

Build the Docker image:

```bash
docker compose build
```

Start the application:

```bash
docker compose run --rm rental-tracker
```

Docker Compose uses a named volume called `rental_data`, mounted at `/data` inside the container.

This allows the SQLite database and application data to persist even when an application container exits and is removed.

To inspect the configured volume:

```bash
docker volume ls
```

To view the resolved Docker Compose configuration:

```bash
docker compose config
```

**Important:** Avoid running `docker compose down -v` unless you intentionally want to delete the persistent volume and its database contents.

## Running Tests

Run all tests:

```bash
mvn clean test
```

Run the full Maven verification:

```bash
mvn clean verify
```

The project uses JUnit 5 for automated testing, including tests for authentication, validation, item management, rental operations, ownership rules, database operations, and logging.

## Test Coverage

The project uses JaCoCo to generate test coverage reports.

Generate the report:

```bash
mvn clean verify
```

Open the generated report:

```text
target/site/jacoco/index.html
```

The latest committed coverage report is available in the `coverage/` directory.

The latest measured coverage is approximately:

- Instruction coverage: **80%**
- Branch coverage: **70%**

These figures represent the current test coverage and are not a claim of 100% coverage.

## Database

The application uses SQLite and stores its data in `rental_tracker.db`.

The database contains three main tables:

- **users** – Stores user accounts and password hashes.
- **listed_items** – Stores items, their owners, descriptions, rental costs, and statuses.
- **rentals** – Stores rental transactions, renters, due dates, and return information.

The project includes a seeded SQLite database with sample users and items for demonstration.

See [ER-Diagram.md](ER-Diagram.md) for the database structure, columns, constraints, and relationships.

## Project Team

| Role        | Name            |
| ----------- | --------------- |
| Team Leader | George Macharia |
| Member      | Esther Muthusi  |
| Member      | Andrew Irungu   |

## Project Repositories

- [Multi-User Rental Tracker – Gitea](https://gitea.kood.tech/georgemacharia/multi-user-rental-tracker)
