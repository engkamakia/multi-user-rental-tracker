
package com.rentaltracker.infrastructure;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.rentaltracker.exception.DatabaseConnectionException;

public class DatabaseConnection {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseConnection.class);

    private final String url;

    public DatabaseConnection() {
        this("jdbc:sqlite:rental_tracker.db");
    }

    public DatabaseConnection(String url) {
        this.url = url;
    }

    public Connection connect() {

        Connection connection = null;

        try {
            connection = DriverManager.getConnection(url);

            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
            }

            LOGGER.atInfo()
                    .addKeyValue("event", "DATABASE_CONNECTION_OPENED")
                    .addKeyValue("database", "SQLite")
                    .log("Database connection established.");

            return wrapConnection(connection);

        } catch (SQLException e) {

            if (connection != null) {
                try {
                    connection.close();

                    LOGGER.atInfo()
                            .addKeyValue("event", "DATABASE_CONNECTION_CLOSED")
                            .addKeyValue("database", "SQLite")
                            .log("Database connection closed after connection setup failure.");

                } catch (SQLException closeException) {
                    e.addSuppressed(closeException);

                    LOGGER.atError()
                            .addKeyValue("event", "DATABASE_CONNECTION_CLOSE_FAILED")
                            .addKeyValue("database", "SQLite")
                            .setCause(closeException)
                            .log("Unable to close database connection.");
                }
            }

            LOGGER.atError()
                    .addKeyValue("event", "DATABASE_CONNECTION_FAILED")
                    .addKeyValue("database", "SQLite")
                    .setCause(e)
                    .log("Unable to connect to the database.");

            throw new DatabaseConnectionException(
                    "Unable to connect to the database.", e);
        }
    }

    private Connection wrapConnection(Connection connection) {

        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] { Connection.class },
                (proxy, method, args) -> {

                    try {
                        Object result = method.invoke(connection, args);

                        if (method.getName().equals("close")
                                && method.getParameterCount() == 0) {

                            LOGGER.atInfo()
                                    .addKeyValue(
                                            "event",
                                            "DATABASE_CONNECTION_CLOSED")
                                    .addKeyValue("database", "SQLite")
                                    .log("Database connection closed.");
                        }

                        return result;

                    } catch (InvocationTargetException e) {

                        Throwable cause = e.getCause();

                        if (method.getName().equals("close")
                                && method.getParameterCount() == 0) {

                            LOGGER.atError()
                                    .addKeyValue(
                                            "event",
                                            "DATABASE_CONNECTION_CLOSE_FAILED")
                                    .addKeyValue("database", "SQLite")
                                    .setCause(cause)
                                    .log("Unable to close database connection.");
                        }

                        throw cause;
                    }
                });
    }

    public void initializeDatabase() throws SQLException, IOException {

        try (Connection connection = connect();
                InputStream input = getClass().getClassLoader()
                        .getResourceAsStream("database/schema.sql")) {

            if (input == null) {
                throw new IOException("Database schema file not found!");
            }

            String schema = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8);

            String[] statements = schema.split(";");

            try (Statement statement = connection.createStatement()) {
                for (String sql : statements) {
                    if (!sql.isBlank()) {
                        statement.execute(sql);
                    }
                }
            }

            LOGGER.atInfo()
                    .addKeyValue("event", "DATABASE_INITIALIZED")
                    .addKeyValue("database", "SQLite")
                    .log("Database schema initialized successfully.");

        } catch (SQLException | IOException e) {

            LOGGER.atError()
                    .addKeyValue("event", "DATABASE_INITIALIZATION_FAILED")
                    .addKeyValue("database", "SQLite")
                    .setCause(e)
                    .log("Database initialization failed.");

            throw e;
        }
    }
}
