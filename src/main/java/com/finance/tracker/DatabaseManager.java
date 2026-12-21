package com.finance.tracker;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private final String jdbcUrl;
    private final Path databaseFile;

    public DatabaseManager() {
        try {
            String localAppData = System.getenv("LOCALAPPDATA");
            Path databaseDirectory;

            if (localAppData != null && !localAppData.isBlank()) {
                databaseDirectory = Paths.get(
                        localAppData,
                        "PersonalFinanceTracker"
                );
            } else {
                databaseDirectory = Paths.get(
                        System.getProperty("user.home"),
                        ".personal-finance-tracker"
                );
            }

            Files.createDirectories(databaseDirectory);
            databaseFile = databaseDirectory.resolve("finance.db");
            jdbcUrl = "jdbc:sqlite:" + databaseFile.toAbsolutePath();

            initializeDatabase();

            System.out.println("Database initialized successfully.");
            System.out.println("Database location: " + databaseFile);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Could not initialize the finance database.",
                    exception
            );
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    /** Returns the full path to the user's local database file. */
    public Path getDatabaseFile() {
        return databaseFile;
    }

    private void initializeDatabase() throws SQLException {
        String createTransactionsTable = """
                CREATE TABLE IF NOT EXISTS transactions (
                    id INTEGER PRIMARY KEY,
                    type TEXT NOT NULL CHECK (type IN ('Income', 'Expense')),
                    amount TEXT NOT NULL,
                    category TEXT NOT NULL,
                    description TEXT NOT NULL,
                    transaction_date TEXT NOT NULL
                )
                """;

        String createBudgetsTable = """
                CREATE TABLE IF NOT EXISTS budgets (
                    category TEXT NOT NULL COLLATE NOCASE,
                    amount TEXT NOT NULL,
                    budget_month TEXT NOT NULL,
                    PRIMARY KEY (category, budget_month)
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(createTransactionsTable);
            statement.executeUpdate(createBudgetsTable);
        }
    }
}
