package com.finance.tracker;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

public class UserInterface {

    private Scanner scanner;

    // Constructor
    public UserInterface(Scanner scanner) {
        this.scanner = scanner;
    }

   

    // Display the main menu
    public void displayMenu() {

        System.out.println("\n===== PERSONAL FINANCE TRACKER =====");
        System.out.println("1. Add Income");
        System.out.println("2. Add Expense");
        System.out.println("3. View Transactions");
        System.out.println("4. View Financial Summary");
        System.out.println("5. Search Transactions");
        System.out.println("6. Delete Transaction");
        System.out.println("7. Monthly Financial Report");
        System.out.println("8. Create or Update Monthly Budget");
        System.out.println("9. View Monthly Budgets");
        System.out.println("10. Exit");

        System.out.print("Choose an option: ");
    }



  

    // Get menu choice
    public int getMenuChoice() {

        try {

            int choice = Integer.parseInt(scanner.nextLine().trim());

            if (choice < 1 || choice > 10) {

                System.out.println(
                        "Please enter a number between 1 and 10."
                );

                return -1;
            }

            return choice;

        } catch (NumberFormatException e) {

            System.out.println(
                    "Invalid input. Please enter a whole number."
            );

            return -1;
        }
    }



    // Get a valid positive financial amount
    public BigDecimal getAmount(String message) {

        while (true) {

            System.out.print(message + " ");

            String input = scanner.nextLine().trim();

            try {

                BigDecimal amount = new BigDecimal(input);

                if (amount.compareTo(BigDecimal.ZERO) > 0) {

                    // Keep money to two decimal places
                    return amount.setScale(2, RoundingMode.HALF_UP);
                }

                System.out.println("Amount must be greater than zero.");

            } catch (NumberFormatException e) {

                System.out.println("Invalid amount. Please enter a valid number.");
            }
        }
    }
    

    // Get a valid transaction date
    public LocalDate getDate() {

        while (true) {

            System.out.print(
                    "Enter transaction date (yyyy-MM-dd): "
            );

            String input = scanner.nextLine().trim();

            try {

                LocalDate date = LocalDate.parse(input);

                return date;

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Invalid date. Please use yyyy-MM-dd, "
                        + "for example 2026-12-18."
                );
            }
        }
    }


    // Get non-empty text
    public String getText(String message) {

        while (true) {

            System.out.print(message + " ");

            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    // Display financial summary
    public void displayFinancialSummary(FinanceManager financeManager) {

        BigDecimal totalIncome = financeManager.getTotalIncome();
        BigDecimal totalExpenses = financeManager.getTotalExpenses();
        BigDecimal balance = financeManager.getBalance();

        System.out.println("\n===== FINANCIAL SUMMARY =====");

        System.out.println("Total Income:    £" +
                totalIncome.toPlainString());

        System.out.println("Total Expenses: £" +
                totalExpenses.toPlainString());

        System.out.println("Current Balance: £" +
                balance.toPlainString());

        System.out.println("Number of Transactions: " +
                financeManager.getTransactionCount());
    }

    // Display all transactions
    public void displayTransactions(FinanceManager financeManager) {

        System.out.println("\n===== ALL TRANSACTIONS =====");

        if (financeManager.getTransactionCount() == 0) {

            System.out.println("No transactions available.");
            return;
        }

        financeManager.sortTransactionsByDate();

        ArrayList<Transaction> transactions =
                financeManager.getTransactions();

        System.out.printf(
                "%-5s %-5s %-10s %-12s %-15s %-22s %-12s%n",
                "No.", "ID", "Type", "Amount", "Category",
                "Description", "Date"
        );

        int transactionNumber = 1;

        for (Transaction transaction : transactions) {

            System.out.printf(
                    "%-5d %-5d %-10s £%-11s %-15s %-22s %-12s%n",
                    transactionNumber,
                    transaction.getId(),
                    transaction.getType(),
                    transaction.getAmount().toPlainString(),
                    transaction.getCategory(),
                    transaction.getDescription(),
                    transaction.getDate()
            );

            transactionNumber++;
        }
    }

    // Search and display matching transactions
    public void searchTransactions(FinanceManager financeManager) {

        System.out.println("\n===== SEARCH TRANSACTIONS =====");

        String keyword = getText(
                "Enter category or description to search:"
        );

        ArrayList<Transaction> results =
                financeManager.searchTransactions(keyword);

        if (results.isEmpty()) {

            System.out.println("\nNo matching transactions found.");
            return;
        }

        System.out.println("\n===== SEARCH RESULTS =====");

        System.out.printf(
                "%-5s %-5s %-10s %-12s %-15s %-22s %-12s%n",
                "No.", "ID", "Type", "Amount", "Category",
                "Description", "Date"
        );

        int transactionNumber = 1;

        for (Transaction transaction : results) {

            System.out.printf(
                    "%-5d %-5d %-10s £%-11s %-15s %-22s %-12s%n",
                    transactionNumber,
                    transaction.getId(),
                    transaction.getType(),
                    transaction.getAmount().toPlainString(),
                    transaction.getCategory(),
                    transaction.getDescription(),
                    transaction.getDate()
            );

            transactionNumber++;
        }
    }

    // Delete a transaction
    public void deleteTransaction(FinanceManager financeManager) {

        System.out.println("\n===== DELETE TRANSACTION =====");

        displayTransactions(financeManager);

        if (financeManager.getTransactionCount() == 0) {
            return;
        }

        System.out.print(
                "\nEnter the transaction ID you want to delete: "
        );

        long id;

        try {

            id = Long.parseLong(scanner.nextLine().trim());

        } catch (NumberFormatException e) {

            System.out.println("Invalid ID. Please enter a whole number.");
            return;
        }

        System.out.print(
                "Are you sure you want to delete this transaction? (yes/no): "
        );

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("yes")) {

            System.out.println("Deletion cancelled.");
            return;
        }

        boolean deleted = financeManager.deleteTransaction(id);

        if (deleted) {

            System.out.println("\nTransaction deleted successfully!");

        } else {

            System.out.println("\nNo transaction found with ID: " + id);
        }
    }
    

    // Display a monthly financial report
    public void displayMonthlyReport(FinanceManager financeManager) {

        System.out.println("\n===== MONTHLY FINANCIAL REPORT =====");

        YearMonth selectedMonth;

        // Ask the user for a valid month
        while (true) {

            System.out.print(
                    "Enter month (yyyy-MM), for example 2026-12: "
            );

            String input = scanner.nextLine().trim();

            try {

                selectedMonth = YearMonth.parse(input);
                break;

            } catch (java.time.format.DateTimeParseException e) {

                System.out.println(
                        "Invalid month. Please use yyyy-MM, "
                        + "for example 2026-12."
                );
            }
        }

        // Get monthly financial figures
        BigDecimal monthlyIncome =
                financeManager.getMonthlyIncome(selectedMonth);

        BigDecimal monthlyExpenses =
                financeManager.getMonthlyExpenses(selectedMonth);

        BigDecimal monthlyBalance =
                financeManager.getMonthlyBalance(selectedMonth);

        int transactionCount =
                financeManager.getMonthlyTransactionCount(selectedMonth);

        // Display the financial summary
        System.out.println("\n===== REPORT FOR " + selectedMonth + " =====");

        System.out.println("Total Income:    £" +
                monthlyIncome.toPlainString());

        System.out.println("Total Expenses: £" +
                monthlyExpenses.toPlainString());

        System.out.println("Monthly Balance: £" +
                monthlyBalance.toPlainString());

        System.out.println("Number of Transactions: " +
                transactionCount);

        // Retrieve transactions for the selected month
        ArrayList<Transaction> monthlyTransactions =
                financeManager.getTransactionsForMonth(selectedMonth);

        // Display monthly transactions
        System.out.println("\n===== MONTHLY TRANSACTIONS =====");

        if (monthlyTransactions.isEmpty()) {

            System.out.println(
                    "No transactions found for this month."
            );

            return;
        }

        System.out.printf(
                "%-5s %-5s %-10s %-12s %-15s %-22s %-12s%n",
                "No.", "ID", "Type", "Amount", "Category",
                "Description", "Date"
        );

        int transactionNumber = 1;

        for (Transaction transaction : monthlyTransactions) {

            System.out.printf(
                    "%-5d %-5d %-10s £%-11s %-15s %-22s %-12s%n",
                    transactionNumber,
                    transaction.getId(),
                    transaction.getType(),
                    transaction.getAmount().toPlainString(),
                    transaction.getCategory(),
                    transaction.getDescription(),
                    transaction.getDate()
            );

            transactionNumber++;
        }
    }
    

    // Create or update a monthly budget
    public void createBudget(FinanceManager financeManager) {

        System.out.println("\n===== CREATE MONTHLY BUDGET =====");

        // Get budget category
        String category = getText("Enter budget category:");

        // Get budget month
        YearMonth selectedMonth;

        while (true) {

            System.out.print(
                    "Enter budget month (yyyy-MM), for example 2026-12: "
            );

            String input = scanner.nextLine().trim();

            try {

                selectedMonth = YearMonth.parse(input);
                break;

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Invalid month. Please use yyyy-MM."
                );
            }
        }

        // Get budget amount
        BigDecimal amount = getAmount(
                "Enter monthly budget amount:"
        );

        // Create Budget object
        Budget budget = new Budget(
                category,
                amount,
                selectedMonth
        );

        // Save budget
        financeManager.addOrUpdateBudget(budget);

        System.out.println("\nBudget saved successfully!");

        System.out.println("Category: " + category);
        System.out.println("Month: " + selectedMonth);
        System.out.println("Budget: £" + amount.toPlainString());
    }

    // Display monthly budgets
    public void displayBudgets(FinanceManager financeManager) {

        System.out.println("\n===== MONTHLY BUDGET REPORT =====");

        // Ask for the month
        YearMonth selectedMonth;

        while (true) {

            System.out.print(
                    "Enter month (yyyy-MM), for example 2026-12: "
            );

            String input = scanner.nextLine().trim();

            try {

                selectedMonth = YearMonth.parse(input);
                break;

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Invalid month. Please use yyyy-MM."
                );
            }
        }

        // Retrieve budgets
        ArrayList<Budget> monthlyBudgets =
                financeManager.getBudgetsForMonth(selectedMonth);

        if (monthlyBudgets.isEmpty()) {

            System.out.println(
                    "No budgets found for " + selectedMonth
            );

            return;
        }

        System.out.println(
                "\n===== BUDGETS FOR " + selectedMonth + " ====="
        );

        for (Budget budget : monthlyBudgets) {

            BigDecimal spending = financeManager.getCategorySpending(
                    budget.getCategory(),
                    selectedMonth
            );

            BigDecimal remaining =
                    financeManager.getBudgetRemaining(budget);

            boolean exceeded =
                    financeManager.isBudgetExceeded(budget);

            System.out.println("\nCategory: " + budget.getCategory());

            System.out.println(
                    "Budget limit: £" + budget.getAmount().toPlainString()
            );

            System.out.println(
                    "Amount spent: £" + spending.toPlainString()
            );

            System.out.println(
                    "Remaining: £" + remaining.toPlainString()
            );

            if (exceeded) {

                System.out.println("WARNING: Budget exceeded!");

            } else {

                System.out.println("Status: Within budget");
            }

            System.out.println("----------------------------------");
        }
    }


    
}
