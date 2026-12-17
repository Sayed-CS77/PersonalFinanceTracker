
package com.finance.tracker;

import java.util.Scanner;

import java.util.ArrayList;

public class UserInterface {

    private Scanner scanner;

    // Constructor
    public UserInterface(Scanner scanner) {
        this.scanner = scanner;
    }

    // Display main menu
    public void displayMenu() {

        System.out.println("\n===== PERSONAL FINANCE TRACKER =====");

        System.out.println("1. Add Income");
        System.out.println("2. Add Expense");
        System.out.println("3. View Transactions");
        System.out.println("4. View Financial Summary");
        System.out.println("5. Search Transactions");
        System.out.println("6. Delete Transaction");
        System.out.println("7. Exit");

        System.out.print("Choose an option: ");
    }

    // Get a valid menu choice
    public int getMenuChoice() {

        System.out.print("Enter your choice: ");

        String input = scanner.nextLine().trim();

        try {

            return Integer.parseInt(input);

        } catch (NumberFormatException e) {

            System.out.println("Invalid input! Please enter a number between 1 and 5.");

            return -1;
        }
    }

    // Get a valid positive amount
    public double getAmount(String message) {

        while (true) {

            System.out.println(message);

            String input = scanner.nextLine().trim();

            try {

                double amount = Double.parseDouble(input);

                if (Double.isFinite(amount) && amount > 0) {

                    return amount;

                } else {

                    System.out.println("Invalid amount! Please enter a number greater than zero.");
                }

            } catch (NumberFormatException e) {

                System.out.println("Invalid input! Please enter a numeric amount.");
            }
        }
    }

    // Get non-empty text
    public String getText(String message) {

        while (true) {

            System.out.println(message);

            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {

                return input;

            } else {

                System.out.println("This field cannot be empty. Please try again.");
            }
        }
    }

    // Display transaction history





    // Display financial summary
    public void displayFinancialSummary(FinanceManager financeManager) {

        System.out.println("\n========== FINANCIAL SUMMARY ==========");

        System.out.printf("Total Income: £%.2f%n",
                financeManager.getTotalIncome());

        System.out.printf("Total Expenses: £%.2f%n",
                financeManager.getTotalExpenses());

        System.out.printf("Current Balance: £%.2f%n",
                financeManager.getBalance());
    }
    

 // Display all transactions
    public void displayTransactions(FinanceManager financeManager) {

        financeManager.sortTransactionsByDate();

        ArrayList<Transaction> transactions =
                financeManager.getTransactions();

        if (transactions.isEmpty()) {

            System.out.println("\nNo transactions available.");

            return;
        }

        System.out.println("\n===== TRANSACTION HISTORY =====");

        System.out.printf("%-5s %-5s %-10s %-12s %-15s %-22s %-12s%n",
                "No.", "ID", "Type", "Amount", "Category",
                "Description", "Date");

        System.out.println("---------------------------------------------------------------------------------------------");

        int transactionNumber = 1;

        for (Transaction transaction : transactions) {

            System.out.printf("%-5d %-5d %-10s £%-11.2f %-15s %-22s %-12s%n",
                    transactionNumber,
                    transaction.getId(),
                    transaction.getType(),
                    transaction.getAmount(),
                    transaction.getCategory(),
                    transaction.getDescription(),
                    transaction.getDate());

            transactionNumber++;
        }

        System.out.println("---------------------------------------------------------------------------------------------");
    }
    
 // Delete a transaction
 // Ask the user to confirm deletion
 // Delete a transaction
    public void deleteTransaction(FinanceManager financeManager) {

        System.out.println("\n===== DELETE TRANSACTION =====");

        // Display all transactions first
        displayTransactions(financeManager);

        // Stop if there are no transactions
        if (financeManager.getTransactionCount() == 0) {
            return;
        }

        // Ask the user for the transaction ID
        System.out.print("\nEnter the transaction ID you want to delete: ");

        long id;

        try {
            id = Long.parseLong(scanner.nextLine().trim());

        } catch (NumberFormatException e) {

            System.out.println("Invalid ID. Please enter a whole number.");
            return;
        }

        // Ask for confirmation
        System.out.print("Are you sure you want to delete this transaction? (yes/no): ");

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("yes")) {

            System.out.println("Deletion cancelled.");
            return;
        }

        // Delete the transaction
        boolean deleted = financeManager.deleteTransaction(id);

        if (deleted) {

            System.out.println("\nTransaction deleted successfully!");

        } else {

            System.out.println("\nNo transaction found with ID: " + id);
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

        System.out.printf("%-5s %-5s %-10s %-12s %-15s %-22s %-12s%n",
                "No.", "ID", "Type", "Amount", "Category",
                "Description", "Date");

        int transactionNumber = 1;

        for (Transaction transaction : results) {

            System.out.printf("%-5d %-5d %-10s £%-11.2f %-15s %-22s %-12s%n",
                    transactionNumber,
                    transaction.getId(),
                    transaction.getType(),
                    transaction.getAmount(),
                    transaction.getCategory(),
                    transaction.getDescription(),
                    transaction.getDate());

            transactionNumber++;
        }
    }

    
}
