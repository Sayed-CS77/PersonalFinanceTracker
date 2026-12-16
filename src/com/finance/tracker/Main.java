
package com.finance.tracker;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        double totalIncome = 0.0;
        double totalExpenses = 0.0;

        while (running) {

            System.out.println("================================");
            System.out.println("   PERSONAL FINANCE TRACKER");
            System.out.println("================================");

            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View Transactions");
            System.out.println("4. Check Balance");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");
            
            
            Transaction grocery = new Transaction(
            	    "Expense",
            	    25.00,
            	    "Groceries",
            	    "Weekly shopping"
            	);

            	System.out.println("Transaction: " + grocery.getType());
            	System.out.println("Amount: £" + grocery.getAmount());
            	System.out.println("Category: " + grocery.getCategory());
            	System.out.println("Description: " + grocery.getDescription());

            int choice = scanner.nextInt();

            switch (choice) {

                case 1:

                    System.out.print("Enter income amount: £");

                    double income = scanner.nextDouble();

                    if (income > 0) {

                        totalIncome = totalIncome + income;

                        System.out.println("Income added successfully!");

                    } else {

                        System.out.println("Invalid amount. Please add positive number");

                    }

                    break;

                case 2:

                    System.out.print("Enter expense amount: £");

                    double expense = scanner.nextDouble();

                    if (expense > 0) {

                        totalExpenses = totalExpenses + expense;

                        System.out.println("Expense added successfully!");

                    } else {

                        System.out.println("Invalid amount.");

                    }

                    break;

                case 3:

                    System.out.println("Transaction history coming soon!");

                    break;

                case 4:

                    double balance = totalIncome - totalExpenses;

                    System.out.println("========== FINANCIAL SUMMARY ==========");

                    System.out.println("Total Income: £" + totalIncome);

                    System.out.println("Total Expenses: £" + totalExpenses);

                    System.out.println("Remaining Balance: £" + balance);

                    System.out.println("=======================================");

                    break;

                case 5:

                    System.out.println("Thank you for using Personal Finance Tracker!");

                    running = false;

                    break;

                default:

                    System.out.println("Invalid choice. Please select between 1 and 5.");

            }

            System.out.println();

        }

        scanner.close();
        
        
        
       

    }

}
