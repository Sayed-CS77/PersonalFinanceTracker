
package com.finance.tracker;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;

public class FinanceManager {

    // Store all transactions
    private ArrayList<Transaction> transactions;

    // Store all budgets
    private ArrayList<Budget> budgets;

    // Constructor
    public FinanceManager() {

        transactions = new ArrayList<>();
        budgets = new ArrayList<>();
    }

    // Add a new transaction
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    // Retrieve all transactions
    public ArrayList<Transaction> getTransactions() {
        return transactions;
    }

    // Calculate total income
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

    // Calculate total expenses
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

    // Calculate current balance
    public BigDecimal getBalance() {

        return getTotalIncome().subtract(
                getTotalExpenses()
        );
    }

    // Get number of transactions
    public int getTransactionCount() {
        return transactions.size();
    }

    // Sort transactions by date, newest first
    public void sortTransactionsByDate() {

        transactions.sort(
                Comparator.comparing(Transaction::getDate).reversed()
        );
    }

    // Search transactions by category or description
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

    // Delete a transaction using its ID
    public boolean deleteTransaction(long id) {

        for (int i = 0; i < transactions.size(); i++) {

            if (transactions.get(i).getId() == id) {

                transactions.remove(i);
                return true;
            }
        }

        return false;
    }

    // Retrieve transactions belonging to a selected month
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

    // Calculate income for a selected month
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

    // Calculate expenses for a selected month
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

    // Calculate balance for a selected month
    public BigDecimal getMonthlyBalance(YearMonth selectedMonth) {

        return getMonthlyIncome(selectedMonth).subtract(
                getMonthlyExpenses(selectedMonth)
        );
    }

    // Count transactions for a selected month
    public int getMonthlyTransactionCount(YearMonth selectedMonth) {

        return getTransactionsForMonth(selectedMonth).size();
    }

    // ==========================================
    // BUDGET MANAGEMENT
    // ==========================================

    // Add a new budget or update an existing budget
    public void addOrUpdateBudget(Budget newBudget) {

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

        budgets.add(newBudget);
    }

    // Retrieve all budgets for a selected month
    public ArrayList<Budget> getBudgetsForMonth(YearMonth selectedMonth) {

        ArrayList<Budget> monthlyBudgets = new ArrayList<>();

        for (Budget budget : budgets) {

            if (budget.getMonth().equals(selectedMonth)) {

                monthlyBudgets.add(budget);
            }
        }

        return monthlyBudgets;
    }

    // Find a budget for a particular category and month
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

    // Calculate spending for a particular category and month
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

    // Calculate remaining budget
    public BigDecimal getBudgetRemaining(Budget budget) {

        BigDecimal spending = getCategorySpending(
                budget.getCategory(),
                budget.getMonth()
        );

        return budget.getAmount().subtract(spending);
    }

    // Check whether the user has exceeded the budget
    public boolean isBudgetExceeded(Budget budget) {

        return getBudgetRemaining(budget).compareTo(
                BigDecimal.ZERO
        ) < 0;
    }
}
