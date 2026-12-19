
package com.finance.tracker;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;

public class FinanceManager {

    // Store all transactions in memory.
    private final ArrayList<Transaction> transactions;

    // Store all budgets in memory.
    private final ArrayList<Budget> budgets;

    // Repositories connect the application to SQLite.
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    // Default constructor for use without database storage.
    public FinanceManager() {
        this(null, null);
    }

    // Constructor for transaction database storage.
    public FinanceManager(TransactionRepository transactionRepository) {
        this(transactionRepository, null);
    }

    // Constructor for both transaction and budget database storage.
    public FinanceManager(
            TransactionRepository transactionRepository,
            BudgetRepository budgetRepository) {

        transactions = new ArrayList<>();
        budgets = new ArrayList<>();

        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;

        // Load saved transactions from SQLite.
        if (transactionRepository != null) {
            try {
                transactions.addAll(
                        transactionRepository.getAllTransactions()
                );

                System.out.println(
                        "Loaded " + transactions.size()
                                + " transactions from the database."
                );

            } catch (SQLException exception) {
                throw new IllegalStateException(
                        "Could not load transactions from the database.",
                        exception
                );
            }
        }

        // Load saved budgets from SQLite.
        if (budgetRepository != null) {
            try {
                budgets.addAll(
                        budgetRepository.getAllBudgets()
                );

                System.out.println(
                        "Loaded " + budgets.size()
                                + " budgets from the database."
                );

            } catch (SQLException exception) {
                throw new IllegalStateException(
                        "Could not load budgets from the database.",
                        exception
                );
            }
        }
    }

    // ==========================================
    // TRANSACTION MANAGEMENT
    // ==========================================

    // Add a new transaction.
    public void addTransaction(Transaction transaction) {

        // Save the transaction to SQLite first.
        if (transactionRepository != null) {
            try {
                transactionRepository.saveTransaction(transaction);

            } catch (SQLException exception) {
                throw new IllegalStateException(
                        "Could not save the transaction.",
                        exception
                );
            }
        }

        // Add it to the in-memory list.
        transactions.add(transaction);
    }

    // Retrieve all transactions.
    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    // Calculate total income.
    public BigDecimal getTotalIncome() {

        BigDecimal totalIncome = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            if (transaction.getType().equals("Income")) {

                totalIncome = totalIncome.add(
                        transaction.getAmount()
                );
            }
        }

        return totalIncome;
    }

    // Calculate total expenses.
    public BigDecimal getTotalExpenses() {

        BigDecimal totalExpenses = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            if (transaction.getType().equals("Expense")) {

                totalExpenses = totalExpenses.add(
                        transaction.getAmount()
                );
            }
        }

        return totalExpenses;
    }

    // Calculate current balance.
    public BigDecimal getBalance() {

        return getTotalIncome().subtract(
                getTotalExpenses()
        );
    }

    // Get the total number of transactions.
    public int getTransactionCount() {
        return transactions.size();
    }

    // Sort transactions by date, newest first.
    public void sortTransactionsByDate() {

        transactions.sort(
                Comparator.comparing(Transaction::getDate).reversed()
        );
    }

    // Search transactions by category or description.
    public ArrayList<Transaction> searchTransactions(String keyword) {

        ArrayList<Transaction> matchingTransactions = new ArrayList<>();

        String searchKeyword = keyword.toLowerCase().trim();

        for (Transaction transaction : transactions) {

            String category = transaction.getCategory().toLowerCase();
            String description = transaction.getDescription().toLowerCase();

            if (category.contains(searchKeyword)
                    || description.contains(searchKeyword)) {

                matchingTransactions.add(transaction);
            }
        }

        return matchingTransactions;
    }

    // Delete a transaction using its ID.
    public boolean deleteTransaction(long id) {

        // Delete the transaction from SQLite first.
        if (transactionRepository != null) {
            try {
                boolean deleted =
                        transactionRepository.deleteTransaction(id);

                if (!deleted) {
                    return false;
                }

            } catch (SQLException exception) {
                throw new IllegalStateException(
                        "Could not delete the transaction.",
                        exception
                );
            }
        }

        // Remove the transaction from memory.
        for (int i = 0; i < transactions.size(); i++) {

            if (transactions.get(i).getId() == id) {

                transactions.remove(i);
                return true;
            }
        }

        return false;
    }

    // Retrieve transactions belonging to a selected month.
    public ArrayList<Transaction> getTransactionsForMonth(
            YearMonth selectedMonth) {

        ArrayList<Transaction> monthlyTransactions = new ArrayList<>();

        for (Transaction transaction : transactions) {

            YearMonth transactionMonth =
                    YearMonth.from(transaction.getDate());

            if (transactionMonth.equals(selectedMonth)) {

                monthlyTransactions.add(transaction);
            }
        }

        monthlyTransactions.sort(
                Comparator.comparing(Transaction::getDate).reversed()
        );

        return monthlyTransactions;
    }

    // Calculate income for a selected month.
    public BigDecimal getMonthlyIncome(YearMonth selectedMonth) {

        BigDecimal monthlyIncome = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            YearMonth transactionMonth =
                    YearMonth.from(transaction.getDate());

            if (transactionMonth.equals(selectedMonth)
                    && transaction.getType().equals("Income")) {

                monthlyIncome = monthlyIncome.add(
                        transaction.getAmount()
                );
            }
        }

        return monthlyIncome;
    }

    // Calculate expenses for a selected month.
    public BigDecimal getMonthlyExpenses(YearMonth selectedMonth) {

        BigDecimal monthlyExpenses = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            YearMonth transactionMonth =
                    YearMonth.from(transaction.getDate());

            if (transactionMonth.equals(selectedMonth)
                    && transaction.getType().equals("Expense")) {

                monthlyExpenses = monthlyExpenses.add(
                        transaction.getAmount()
                );
            }
        }

        return monthlyExpenses;
    }

    // Calculate the balance for a selected month.
    public BigDecimal getMonthlyBalance(YearMonth selectedMonth) {

        return getMonthlyIncome(selectedMonth).subtract(
                getMonthlyExpenses(selectedMonth)
        );
    }

    // Count transactions for a selected month.
    public int getMonthlyTransactionCount(YearMonth selectedMonth) {

        return getTransactionsForMonth(selectedMonth).size();
    }

    // ==========================================
    // BUDGET MANAGEMENT
    // ==========================================

    // Add a new budget or update an existing budget.
    public void addOrUpdateBudget(Budget newBudget) {

        // Save the budget to SQLite first.
        if (budgetRepository != null) {
            try {
                budgetRepository.saveBudget(newBudget);

            } catch (SQLException exception) {
                throw new IllegalStateException(
                        "Could not save the budget.",
                        exception
                );
            }
        }

        // Update an existing budget in memory.
        for (Budget existingBudget : budgets) {

            boolean sameCategory =
                    existingBudget.getCategory().equalsIgnoreCase(
                            newBudget.getCategory()
                    );

            boolean sameMonth =
                    existingBudget.getMonth().equals(
                            newBudget.getMonth()
                    );

            if (sameCategory && sameMonth) {

                existingBudget.setAmount(newBudget.getAmount());

                return;
            }
        }

        // Add a new budget if one does not already exist.
        budgets.add(newBudget);
    }

    // Retrieve all budgets for a selected month.
    public ArrayList<Budget> getBudgetsForMonth(YearMonth selectedMonth) {

        ArrayList<Budget> monthlyBudgets = new ArrayList<>();

        for (Budget budget : budgets) {

            if (budget.getMonth().equals(selectedMonth)) {

                monthlyBudgets.add(budget);
            }
        }

        return monthlyBudgets;
    }

    // Find a budget for a particular category and month.
    public Budget getBudgetForCategory(
            String category, YearMonth selectedMonth) {

        for (Budget budget : budgets) {

            if (budget.getCategory().equalsIgnoreCase(category)
                    && budget.getMonth().equals(selectedMonth)) {

                return budget;
            }
        }

        return null;
    }

    // Calculate spending for a particular category and month.
    public BigDecimal getCategorySpending(
            String category, YearMonth selectedMonth) {

        BigDecimal totalSpending = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {

            YearMonth transactionMonth =
                    YearMonth.from(transaction.getDate());

            boolean sameCategory =
                    transaction.getCategory().equalsIgnoreCase(category);

            boolean sameMonth =
                    transactionMonth.equals(selectedMonth);

            boolean isExpense =
                    transaction.getType().equals("Expense");

            if (sameCategory && sameMonth && isExpense) {

                totalSpending = totalSpending.add(
                        transaction.getAmount()
                );
            }
        }

        return totalSpending;
    }

    // Calculate the remaining budget.
    public BigDecimal getBudgetRemaining(Budget budget) {

        BigDecimal spending = getCategorySpending(
                budget.getCategory(),
                budget.getMonth()
        );

        return budget.getAmount().subtract(spending);
    }

    // Check whether a budget has been exceeded.
    public boolean isBudgetExceeded(Budget budget) {

        return getBudgetRemaining(budget).compareTo(
                BigDecimal.ZERO
        ) < 0;
    }
}
