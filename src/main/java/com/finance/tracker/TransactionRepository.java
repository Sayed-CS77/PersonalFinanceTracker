
package com.finance.tracker;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {

    private final DatabaseManager databaseManager;

    // Constructor
    public TransactionRepository(DatabaseManager databaseManager) {

        this.databaseManager = databaseManager;
    }

    // Save a transaction to SQLite
    public void saveTransaction(Transaction transaction)
            throws SQLException {

        String sql = """
                INSERT INTO transactions
                (id, type, amount, category, description, transaction_date)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection connection =
                        databaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setLong(1, transaction.getId());

            statement.setString(2, transaction.getType());

            statement.setString(
                    3,
                    transaction.getAmount().toPlainString()
            );

            statement.setString(4, transaction.getCategory());

            statement.setString(5, transaction.getDescription());

            statement.setString(
                    6,
                    transaction.getDate().toString()
            );

            statement.executeUpdate();
        }
    }

    // Retrieve all transactions from SQLite
    public List<Transaction> getAllTransactions()
            throws SQLException {

        List<Transaction> transactions = new ArrayList<>();

        String sql = """
                SELECT id, type, amount, category,
                       description, transaction_date
                FROM transactions
                ORDER BY transaction_date DESC, id DESC
                """;

        try (
                Connection connection =
                        databaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                long id = resultSet.getLong("id");

                String type = resultSet.getString("type");

                BigDecimal amount = new BigDecimal(
                        resultSet.getString("amount")
                );

                String category =
                        resultSet.getString("category");

                String description =
                        resultSet.getString("description");

                LocalDate date = LocalDate.parse(
                        resultSet.getString("transaction_date")
                );

                Transaction transaction = new Transaction(
                        id,
                        type,
                        amount,
                        category,
                        description,
                        date
                );

                transactions.add(transaction);
            }
        }

        return transactions;
    }

    // Delete a transaction using its ID
    public boolean deleteTransaction(long id)
            throws SQLException {

        String sql = "DELETE FROM transactions WHERE id = ?";

        try (
                Connection connection =
                        databaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setLong(1, id);

            int affectedRows = statement.executeUpdate();

            return affectedRows > 0;
        }
    }
}
