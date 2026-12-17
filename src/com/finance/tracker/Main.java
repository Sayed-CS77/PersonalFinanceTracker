
package com.finance.tracker;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Create Scanner
        Scanner scanner = new Scanner(System.in);

        // Create FinanceManager object
        FinanceManager financeManager = new FinanceManager();

        // Create UserInterface object
        UserInterface userInterface = new UserInterface(scanner);

        boolean running = true;

        // Main application loop
        while (running) {

            // Display menu
            userInterface.displayMenu();

            // Get menu choice
            int choice = userInterface.getMenuChoice();

            switch (choice) {

                // ADD INCOME
                case 1:

                    double income = userInterface.getAmount(
                            "Enter income amount:"
                    );

                    if (income > 0) {

                        String incomeCategory = userInterface.getText(
                                "Enter income category:"
                        );

                        String incomeDescription = userInterface.getText(
                                "Enter description:"
                        );

                        Transaction incomeTransaction = new Transaction(
                                "Income",
                                income,
                                incomeCategory,
                                incomeDescription
                        );

                        financeManager.addTransaction(incomeTransaction);

                        System.out.println("Income added successfully!");
                    }

                    break;

                // ADD EXPENSE
                case 2:

                    double expense = userInterface.getAmount(
                            "Enter expense amount:"
                    );

                    if (expense > 0) {

                        String expenseCategory = userInterface.getText(
                                "Enter expense category:"
                        );

                        String expenseDescription = userInterface.getText(
                                "Enter description:"
                        );

                        Transaction expenseTransaction = new Transaction(
                                "Expense",
                                expense,
                                expenseCategory,
                                expenseDescription
                        );

                        financeManager.addTransaction(expenseTransaction);

                        System.out.println("Expense added successfully!");
                    }

                    break;

                // VIEW TRANSACTIONS
                case 3:

                    userInterface.displayTransactions(financeManager);

                    break;

                // CHECK BALANCE
                case 4:

                    userInterface.displayFinancialSummary(financeManager);

                    break;

                // EXIT APPLICATION
                case 5:

                    System.out.println("Thank you for using Personal Finance Tracker!");

                    running = false;

                    break;

                // INVALID OPTION
                default:

                    System.out.println("Invalid choice. Please select 1-5.");

                    break;
            }

            System.out.println();
        }

        // Close Scanner
        scanner.close();
    }
}
