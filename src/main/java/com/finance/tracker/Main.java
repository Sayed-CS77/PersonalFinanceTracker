
package com.finance.tracker;

import java.math.BigDecimal;
import java.time.LocalDate;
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

                    BigDecimal income = userInterface.getAmount(
                            "Enter income amount:"
                    );

                    String incomeCategory = userInterface.getText(
                            "Enter income category:"
                    );

                    String incomeDescription = userInterface.getText(
                            "Enter description:"
                    );

                    LocalDate incomeDate = userInterface.getDate();

                    Transaction incomeTransaction = new Transaction(
                            "Income",
                            income,
                            incomeCategory,
                            incomeDescription,
                            incomeDate
                    );

                    financeManager.addTransaction(incomeTransaction);

                    System.out.println("Income added successfully!");

                    break;

                // ADD EXPENSE
                case 2:

                    BigDecimal expense = userInterface.getAmount(
                            "Enter expense amount:"
                    );

                    String expenseCategory = userInterface.getText(
                            "Enter expense category:"
                    );

                    String expenseDescription = userInterface.getText(
                            "Enter description:"
                    );

                    LocalDate expenseDate = userInterface.getDate();

                    Transaction expenseTransaction = new Transaction(
                            "Expense",
                            expense,
                            expenseCategory,
                            expenseDescription,
                            expenseDate
                    );

                    financeManager.addTransaction(expenseTransaction);

                    System.out.println("Expense added successfully!");

                    break;

                // VIEW TRANSACTIONS
                case 3:

                    userInterface.displayTransactions(financeManager);

                    break;

                // VIEW FINANCIAL SUMMARY
                case 4:

                    userInterface.displayFinancialSummary(financeManager);

                    break;

                // SEARCH TRANSACTIONS
                case 5:

                    userInterface.searchTransactions(financeManager);

                    break;

                // DELETE TRANSACTION
                case 6:

                    userInterface.deleteTransaction(financeManager);

                    break;

                // MONTHLY FINANCIAL REPORT
                case 7:

                    userInterface.displayMonthlyReport(financeManager);

                    break;

                // EXIT APPLICATION

                    // CREATE OR UPDATE MONTHLY BUDGET
                    case 8:

                        userInterface.createBudget(financeManager);

                        break;

                    // VIEW MONTHLY BUDGETS
                    case 9:

                        userInterface.displayBudgets(financeManager);

                        break;

                    // EXIT APPLICATION
                    case 10:

                        running = false;

                        System.out.println(
                                "Thank you for using Personal Finance Tracker!"
                        );

                        break;

            }

            System.out.println();
        }

        // Close Scanner
        scanner.close();
    }
}
