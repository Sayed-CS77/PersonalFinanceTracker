
package com.finance.tracker;

import java.util.Scanner;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        

        boolean running = true;
//
//        double totalIncome = 0.0;
//        double totalExpenses = 0.0;
        ArrayList<Transaction> transactions = new ArrayList<>();
        
        
        
        
  
        	
        	
        	System.out.println("\n--- Stored Transactions ---");

        	for (Transaction transaction : transactions) {

        	    System.out.println("Type: " + transaction.getType());
        	    System.out.println("Amount: £" + transaction.getAmount());
        	    System.out.println("Category: " + transaction.getCategory());
        	    System.out.println("Description: " + transaction.getDescription());

        	    System.out.println("--------------------------");
        	}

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

                System.out.println("Enter income amount:");
                double income = scanner.nextDouble();
                scanner.nextLine();

                if (income > 0) {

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


            case 2:

                System.out.println("Enter expense amount:");
                double expense = scanner.nextDouble();
                scanner.nextLine();

                if (expense > 0) {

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


            case 3:

                System.out.println("\n--- Transaction History ---");

                if (transactions.isEmpty()) {

                    System.out.println("No transactions found.");

                } else {

                    for (Transaction transaction : transactions) {

                        System.out.println("Type: " + transaction.getType());
                        System.out.println("Amount: £" + transaction.getAmount());
                        System.out.println("Category: " + transaction.getCategory());
                        System.out.println("Description: " + transaction.getDescription());

                        System.out.println("--------------------------");
                    }
                }

                break;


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

                System.out.println("\n--- Financial Summary ---");
                System.out.println("Total Income: £" + totalIncome);
                System.out.println("Total Expenses: £" + totalExpenses);
                System.out.println("Current Balance: £" + balance);

                break;


            case 5:

                System.out.println("Thank you for using Personal Finance Tracker!");

                running = false;

                break;


            default:

                System.out.println("Invalid choice. Please select 1-5.");

        }

            System.out.println();

        }

        scanner.close();
        
        
        
       

    }

}
