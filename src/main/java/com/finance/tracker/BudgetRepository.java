
package com.finance.tracker;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class BudgetRepository {

    private final DatabaseManager databaseManager;

    public BudgetRepository(DatabaseManager databaseManager) {

        this.databaseManager = databaseManager;
    }

    // Save a budget or update an existing budget.
    public void saveBudget(Budget budget) throws SQLException {

        String sql = """
                INSERT INTO budgets (category, amount, budget_month)
                VALUES (?, ?, ?)
                ON CONFLICT(category, budget_month)
                DO UPDATE SET amount = excluded.amount
                """;

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, budget.getCategory());

            statement.setString(
                    2,
                    budget.getAmount().toPlainString()
            );

            statement.setString(
                    3,
                    budget.getMonth().toString()
            );

            statement.executeUpdate();
        }
    }

    // Retrieve all budgets saved in the database.
    public List<Budget> getAllBudgets() throws SQLException {

        List<Budget> budgets = new ArrayList<>();

        String sql = """
                SELECT category, amount, budget_month
                FROM budgets
                ORDER BY budget_month DESC, category ASC
                """;

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                String category =
                        resultSet.getString("category");

                BigDecimal amount = new BigDecimal(
                        resultSet.getString("amount")
                );

                YearMonth month = YearMonth.parse(
                        resultSet.getString("budget_month")
                );

                Budget budget = new Budget(
                        category,
                        amount,
                        month
                );

                budgets.add(budget);
            }
        }

        return budgets;
    }
}
