
package com.finance.tracker;

import java.util.Scanner;

public class UserInterface {

    private Scanner scanner;

    // Constructor
    public UserInterface(Scanner scanner) {
        this.scanner = scanner;
    }

    // Display main menu
    public void displayMenu() {

        System.out.println("================================");
        System.out.println("   PERSONAL FINANCE TRACKER");
        System.out.println("================================");
        System.out.println("1. Add Income");
        System.out.println("2. Add Expense");
        System.out.println("3. View Transactions");
        System.out.println("4. Check Balance");
        System.out.println("5. Exit");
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

 // Display transaction history
 public void displayTransactions(FinanceManager financeManager) {
	// Sort transactions before displaying them
	 financeManager.sortTransactionsByDate();

     System.out.println("\n================ TRANSACTION HISTORY ================");

     if (financeManager.getTransactions().isEmpty()) {

         System.out.println("No transactions found.");

     } else {

         System.out.printf("%-5s %-10s %-12s %-15s %-22s %-12s%n",
                 "No.", "Type", "Amount", "Category", "Description", "Date");

         System.out.println("---------------------------------------------------------------------------------------");

         int transactionNumber = 1;

         for (Transaction transaction : financeManager.getTransactions()) {

             System.out.printf("%-5d %-10s £%-11.2f %-15s %-22s %-12s%n",
                     transactionNumber,
                     transaction.getType(),
                     transaction.getAmount(),
                     transaction.getCategory(),
                     transaction.getDescription(),
                     transaction.getDate());

             transactionNumber++;
         }

         System.out.println("---------------------------------------------------------------------------------------");

         System.out.println("Total transactions: " + financeManager.getTransactionCount());
     }
 }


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
}
