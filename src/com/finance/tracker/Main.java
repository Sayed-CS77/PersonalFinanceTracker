
package com.finance.tracker;

import java.util.Scanner;
import java.util.ArrayList;


public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        // Store all transactions
        ArrayList<Transaction> transactions = new ArrayList<>();

        while (running) {

            // Display application menu
            System.out.println("================================");
            System.out.println("   PERSONAL FINANCE TRACKER");
            System.out.println("================================");
            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View Transactions");
            System.out.println("4. Check Balance");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");

            if (!scanner.hasNextInt()) {

            	System.out.println("Invalid choice! Please select an option between 1 and 5.");

                scanner.nextLine();

                continue;
            }

            int choice = scanner.nextInt();

            

            switch (choice) {

                // ADD INCOME
                case 1:

                    System.out.println("Enter income amount:");
                    if (!scanner.hasNextDouble()) {

                        System.out.println("Invalid input! Please enter a valid amount.");

                        scanner.nextLine();

                        break;
                    }

                    double income = scanner.nextDouble();
                    scanner.nextLine();

                    if (Double.isFinite(income) && income > 0)  {

                        System.out.println("Enter income category:");
                        String incomeCategory = scanner.nextLine();

                        System.out.println("Enter description:");
                        String incomeDescription = scanner.nextLine();

                        Transaction incomeTransaction = new Transaction(
                                "Income",
                                income,
                                incomeCategory,
                                incomeDescription
                        );

                        transactions.add(incomeTransaction);

                        System.out.println("Income added successfully!");

                    } else {

                        System.out.println("Invalid amount!");
                    }

                    break;

                // ADD EXPENSE
                case 2:

                    System.out.println("Enter expense amount:");
                    if (!scanner.hasNextDouble()) {

                        System.out.println("Invalid input! Please enter a valid amount.");

                        scanner.nextLine();

                        break;
                    }

                    double expense = scanner.nextDouble();
                    scanner.nextLine();

                    if (Double.isFinite(expense) && expense > 0) {

                        System.out.println("Enter expense category:");
                        String expenseCategory = scanner.nextLine();

                        System.out.println("Enter description:");
                        String expenseDescription = scanner.nextLine();

                        Transaction expenseTransaction = new Transaction(
                                "Expense",
                                expense,
                                expenseCategory,
                                expenseDescription
                        );

                        transactions.add(expenseTransaction);

                        System.out.println("Expense added successfully!");

                    } else {

                        System.out.println("Invalid amount!");
                    }

                    break;

                // VIEW TRANSACTIONS
                case 3:

                    System.out.println("\n========== TRANSACTION HISTORY ==========");

                    if (transactions.isEmpty()) {

                        System.out.println("No transactions found.");

                    } else {

                        System.out.printf("%-5s %-10s %-12s %-18s %-25s%n",
                                "No.", "Type", "Amount", "Category", "Description");

                        System.out.println("--------------------------------------------------------------------------");

                        int transactionNumber = 1;

                        for (Transaction transaction : transactions) {

                            System.out.printf("%-5d %-10s £%-11.2f %-18s %-25s%n",
                                    transactionNumber,
                                    transaction.getType(),
                                    transaction.getAmount(),
                                    transaction.getCategory(),
                                    transaction.getDescription());

                            transactionNumber++;
                        }

                        System.out.println("--------------------------------------------------------------------------");
                        System.out.println("Total transactions: " + transactions.size());
                    }

                    break;

                // CHECK BALANCE
                case 4:

                    double totalIncome = 0;
                    double totalExpenses = 0;

                    for (Transaction transaction : transactions) {

                        if (transaction.getType().equals("Income")) {

                            totalIncome += transaction.getAmount();

                        } else if (transaction.getType().equals("Expense")) {

                            totalExpenses += transaction.getAmount();
                        }
                    }

                    double balance = totalIncome - totalExpenses;

                    System.out.println("\n========== FINANCIAL SUMMARY ==========");
                    System.out.printf("Total Income: £%.2f%n", totalIncome);
                    System.out.printf("Total Expenses: £%.2f%n", totalExpenses);
                    System.out.printf("Current Balance: £%.2f%n", balance);

                    break;

                // EXIT APPLICATION
                case 5:

                    System.out.println("Thank you for using Personal Finance Tracker!");

                    running = false;

                    break;

                // INVALID MENU OPTION
                default:

                    System.out.println("Invalid choice. Please select 1-5.");

            }

            System.out.println();
        }

        scanner.close();
    }
}
